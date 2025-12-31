package com.example.messenger53_1_supess.screen.chat.Message

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.messenger53_1_supess.DataMessanger
import com.example.messenger53_1_supess.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor() : ViewModel() {

    private val TAG = "MessageViewModel"

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages = _messages.asStateFlow()

    private var messageListener: ValueEventListener? = null

    fun sendMessage(channelID: String, messageText: String) {
        if (messageText.isBlank()) {
            Log.d(TAG, "Пустое сообщение")
            return
        }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Log.e(TAG, "Пользователь не авторизован")
            return
        }

        // Создаем сообщение
        val messageKey = database.child(DataMessanger.NODE_CHANNELS)
            .child(channelID)
            .child(DataMessanger.NODE_MESSAGES)
            .push()
            .key ?: return

        val message = Message(
            id = messageKey,
            senderId = currentUser.uid,
            senderName = currentUser.displayName ?: "Аноним",
            message = messageText,
            channelId = channelID,
            createdAT = System.currentTimeMillis(),
            read = false
        )

        // 1. Сохраняем сообщение в канале
        database.child(DataMessanger.NODE_CHANNELS)
            .child(channelID)
            .child(DataMessanger.NODE_MESSAGES)
            .child(messageKey)
            .setValue(message)
            .addOnSuccessListener {
                Log.d(TAG, "Сообщение отправлено: $messageText")

                // 2. Обновляем последнее сообщение в канале
                updateLastMessage(channelID, messageText)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Ошибка отправки: ${e.message}")
            }
    }

    private fun updateLastMessage(channelID: String, messageText: String) {
        val updates = hashMapOf<String, Any>(
            DataMessanger.CHILD_LAST_MESSAGE to messageText,
            DataMessanger.CHILD_LAST_MESSAGE_TIME to System.currentTimeMillis()
        )

        database.child(DataMessanger.NODE_CHANNELS)
            .child(channelID)
            .updateChildren(updates)
            .addOnFailureListener { e ->
                Log.e(TAG, "Ошибка обновления последнего сообщения: ${e.message}")
            }
    }

    fun listenForMessages(channelID: String) {
        // Удаляем предыдущий слушатель если есть
        messageListener?.let {
            database.child(DataMessanger.NODE_CHANNELS)
                .child(channelID)
                .child(DataMessanger.NODE_MESSAGES)
                .removeEventListener(it)
        }

        messageListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messagesList = mutableListOf<Message>()

                snapshot.children.forEach { data ->
                    try {
                        val message = data.getValue(Message::class.java)
                        message?.let {
                            // Сохраняем ID сообщения
                            val messageWithId = it.copy(id = data.key ?: "")
                            messagesList.add(messageWithId)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Ошибка парсинга сообщения: ${e.message}")
                    }
                }

                // Сортируем по времени (старые сверху)
                val sortedMessages = messagesList.sortedBy { it.createdAT }
                _messages.value = sortedMessages

                Log.d(TAG, "Загружено ${sortedMessages.size} сообщений для канала $channelID")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Ошибка загрузки сообщений: ${error.message}")
            }
        }

        // Добавляем слушатель с сортировкой по времени
        database.child(DataMessanger.NODE_CHANNELS)
            .child(channelID)
            .child(DataMessanger.NODE_MESSAGES)
            .orderByChild(DataMessanger.CHILD_CREATED_AT)
            .addValueEventListener(messageListener!!)
    }

    // Отметить сообщения как прочитанные
    fun markMessagesAsRead(channelID: String) {
        val currentUserId = auth.currentUser?.uid ?: return

        database.child(DataMessanger.NODE_CHANNELS)
            .child(channelID)
            .child(DataMessanger.NODE_MESSAGES)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.children.forEach { messageSnapshot ->
                    val message = messageSnapshot.getValue(Message::class.java)
                    // Если сообщение от другого пользователя и не прочитано
                    if (message?.senderId != currentUserId && message?.read == false) {
                        database.child(DataMessanger.NODE_CHANNELS)
                            .child(channelID)
                            .child(DataMessanger.NODE_MESSAGES)
                            .child(messageSnapshot.key ?: "")
                            .child(DataMessanger.CHILD_READ)
                            .setValue(true)
                    }
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        // Удаляем слушатель при уничтожении ViewModel
        messageListener?.let {
            database.removeEventListener(it)
        }
    }
}