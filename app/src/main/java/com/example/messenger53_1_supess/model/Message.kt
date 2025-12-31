package com.example.messenger53_1_supess.model

data class Message(
    val id: String = "",
    val message: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderImage: String? = null,  // опционально
    val imageUrl: String? = null,     // опционально
    val channelId: String = "",
    val createdAT: Long = System.currentTimeMillis(),
    val read: Boolean = false
)