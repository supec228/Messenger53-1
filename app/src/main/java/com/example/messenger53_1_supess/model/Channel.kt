package com.example.messenger53_1_supess.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Channel(
    val id: String = "",
    val name: String = "",
    val participants: Map<String, Boolean> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val createdAT: Long = System.currentTimeMillis(),
    val type: String = "group"  // "private" или "group"
) {
    // Дополнительные методы для удобства

    fun getDisplayName(currentUserId: String): String {
        return if (type == "private") {
            // Для приватного чата получаем имя собеседника
            val otherParticipantId = participants.keys.firstOrNull { it != currentUserId }
            otherParticipantId?.let { "Пользователь ${it.take(8)}" } ?: name
        } else {
            name
        }
    }

    fun isUserParticipant(userId: String): Boolean {
        return participants.containsKey(userId)
    }

    fun getOtherParticipantId(currentUserId: String): String? {
        return participants.keys.firstOrNull { it != currentUserId }
    }

    companion object {
        fun createGroupChannel(
            name: String,
            creatorId: String,
            participants: List<String> = emptyList()
        ): Channel {
            val allParticipants = mutableMapOf<String, Boolean>()
            allParticipants[creatorId] = true
            participants.forEach { allParticipants[it] = true }

            return Channel(
                name = name,
                participants = allParticipants,
                lastMessage = "Чат создан",
                lastMessageTime = System.currentTimeMillis(),
                createdAT = System.currentTimeMillis(),
                type = "group"
            )
        }

        fun createPrivateChannel(
            user1Id: String,
            user2Id: String
        ): Channel {
            return Channel(
                name = "Приватный чат",
                participants = mapOf(
                    user1Id to true,
                    user2Id to true
                ),
                lastMessage = "Чат создан",
                lastMessageTime = System.currentTimeMillis(),
                createdAT = System.currentTimeMillis(),
                type = "private"
            )
        }
    }
}

