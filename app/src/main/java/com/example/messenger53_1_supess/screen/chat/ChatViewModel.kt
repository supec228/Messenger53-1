package com.example.messenger53_1_supess.screen.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.messenger53_1_supess.DataMessanger
import com.example.messenger53_1_supess.model.Channel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {

    private val TAG = "ChatViewModel"

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels = _channels.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filteredChannels = MutableStateFlow<List<Channel>>(emptyList())
    val filteredChannels = _filteredChannels.asStateFlow()

    private var channelsListener: ValueEventListener? = null

    init {
        Log.d(TAG, "ChatViewModel создан")
        listenForChannels()
    }

    private fun listenForChannels() {
        val currentUserId = auth.currentUser?.uid

        if (currentUserId == null) {
            Log.e(TAG, "❌ ОШИБКА: Нет текущего пользователя в listenForChannels()")
            return
        }

        Log.d(TAG, "✅ Начинаю слушать чаты для пользователя: $currentUserId")

        // Удаляем старый слушатель если есть
        channelsListener?.let {
            database.child(DataMessanger.NODE_CHANNELS).removeEventListener(it)
            Log.d(TAG, "Удален старый слушатель")
        }

        channelsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(TAG, "📥 Получены данные из Firebase, детей: ${snapshot.childrenCount}")

                val channelsList = mutableListOf<Channel>()

                snapshot.children.forEach { data ->
                    try {
                        val channel = data.getValue(Channel::class.java)

                        if (channel == null) {
                            Log.w(TAG, "Канал null для ключа: ${data.key}")
                            return@forEach
                        }

                        Log.d(TAG, "📖 Прочитан канал: '${channel.name}', ключ: ${data.key}")

                        // Проверяем, есть ли текущий пользователь среди участников
                        val participants = channel.participants ?: emptyMap()
                        Log.d(TAG, "   Участники: $participants")

                        if (participants.containsKey(currentUserId)) {
                            val channelWithId = channel.copy(id = data.key ?: "")
                            channelsList.add(channelWithId)
                            Log.d(TAG, "   ✅ Добавлен канал: '${channel.name}'")
                        } else {
                            Log.d(TAG, "   ❌ Пропущен канал: пользователь не участник")
                        }

                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Ошибка парсинга канала: ${e.message}")
                    }
                }

                // Сортируем по времени последнего сообщения (новые сверху)
                val sortedChannels = channelsList.sortedByDescending {
                    it.lastMessageTime
                }

                _channels.value = sortedChannels
                filterChannels() // Обновляем отфильтрованный список

                Log.d(TAG, "📊 Загружено ${sortedChannels.size} чатов")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "❌ Ошибка загрузки чатов: ${error.message}")
            }
        }

        // Добавляем слушатель для всех каналов
        database.child(DataMessanger.NODE_CHANNELS)
            .addValueEventListener(channelsListener!!)

        Log.d(TAG, "👂 Слушатель добавлен для пути: ${DataMessanger.NODE_CHANNELS}")
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        filterChannels()
    }

    private fun filterChannels() {
        val query = _searchQuery.value.lowercase(Locale.getDefault())
        val allChannels = _channels.value

        if (query.isBlank()) {
            _filteredChannels.value = allChannels
        } else {
            _filteredChannels.value = allChannels.filter { channel ->
                channel.name.lowercase(Locale.getDefault()).contains(query) ||
                        channel.lastMessage.lowercase(Locale.getDefault()).contains(query)
            }
        }
        Log.d(TAG, "🔍 Отфильтровано ${_filteredChannels.value.size} чатов по запросу: '$query'")
    }

    fun addChannel(name: String) {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            Log.e(TAG, "❌ ОШИБКА создания чата: Пользователь не авторизован")
            return
        }

        if (name.isBlank()) {
            Log.e(TAG, "❌ ОШИБКА: Имя канала не может быть пустым")
            return
        }

        Log.d(TAG, "🆕 Попытка создать чат: '$name' для пользователя: ${currentUser.uid}")

        val key = database.child(DataMessanger.NODE_CHANNELS).push().key

        if (key == null) {
            Log.e(TAG, "❌ ОШИБКА: Не удалось сгенерировать ключ для чата")
            return
        }

        Log.d(TAG, "🔑 Сгенерирован ключ чата: $key")

        // Создаем групповой чат
        val channel = Channel(
            id = key,
            name = name,
            participants = mapOf(currentUser.uid to true),
            lastMessage = "Чат создан",
            lastMessageTime = System.currentTimeMillis(),
            createdAT = System.currentTimeMillis(),
            type = "group"
        )

        // Сохраняем в Firebase
        database.child(DataMessanger.NODE_CHANNELS)
            .child(key)
            .setValue(channel)
            .addOnSuccessListener {
                Log.d(TAG, "✅ Чат успешно создан в Firebase: '$name' (ID: $key)")
                _searchQuery.value = "" // Очищаем поле поиска
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ ОШИБКА создания чата: ${e.message}")
            }
    }

    // Создать приватный чат с пользователем (пока не используется)
    fun createPrivateChat(otherUserId: String, otherUserName: String): String {
        val currentUser = auth.currentUser ?: return ""

        // Создаем уникальный ID для приватного чата
        val sortedIds = listOf(currentUser.uid, otherUserId).sorted()
        val chatId = sortedIds.joinToString("_")

        // Проверяем, существует ли уже такой чат
        database.child(DataMessanger.NODE_CHANNELS)
            .child(chatId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    // Создаем новый приватный чат
                    val channel = Channel(
                        id = chatId,
                        name = otherUserName,
                        participants = mapOf(
                            currentUser.uid to true,
                            otherUserId to true
                        ),
                        lastMessage = "Чат создан",
                        lastMessageTime = System.currentTimeMillis(),
                        createdAT = System.currentTimeMillis(),
                        type = "private"
                    )

                    database.child(DataMessanger.NODE_CHANNELS)
                        .child(chatId)
                        .setValue(channel)
                        .addOnSuccessListener {
                            Log.d(TAG, "✅ Приватный чат создан с $otherUserName")
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "❌ Ошибка создания приватного чата: ${e.message}")
                        }
                } else {
                    Log.d(TAG, "ℹ️ Приватный чат уже существует: $chatId")
                }
            }

        return chatId
    }

    // Получить имя собеседника для приватного чата
    fun getOtherUserName(channel: Channel): String {
        val currentUserId = auth.currentUser?.uid ?: return channel.name

        if (channel.type == "private") {
            val participants = channel.participants ?: emptyMap()
            val otherUserId = participants.keys.firstOrNull { it != currentUserId }
            return otherUserId?.let { "Пользователь ${it.take(8)}" } ?: channel.name
        }

        return channel.name
    }

    // Обновить последнее сообщение в канале
    fun updateLastMessage(channelId: String, messageText: String) {
        val updates = hashMapOf<String, Any>(
            DataMessanger.CHILD_LAST_MESSAGE to messageText,
            DataMessanger.CHILD_LAST_MESSAGE_TIME to System.currentTimeMillis()
        )

        database.child(DataMessanger.NODE_CHANNELS)
            .child(channelId)
            .updateChildren(updates)
            .addOnSuccessListener {
                Log.d(TAG, "✅ Обновлено последнее сообщение для канала $channelId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Ошибка обновления последнего сообщения: ${e.message}")
            }
    }

    override fun onCleared() {
        super.onCleared()
        // Удаляем слушатель
        channelsListener?.let {
            database.child(DataMessanger.NODE_CHANNELS).removeEventListener(it)
            Log.d(TAG, "👋 Слушатель удален при очистке ViewModel")
        }
    }
}