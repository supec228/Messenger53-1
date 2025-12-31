package com.example.messenger53_1_supess

object DataMessanger {
    var chatName: String = ""

    // Основные узлы базы данных
    const val NODE_CHANNELS = "channels"
    const val NODE_MESSAGES = "messages"
    const val NODE_USERS = "users"
    const val NODE_INDIVIDUAL_MESSAGES = "individual_messages"

    // Поля для сообщений
    const val CHILD_MESSAGE = "message"
    const val CHILD_SENDER_ID = "senderId"
    const val CHILD_SENDER_NAME = "senderName"
    const val CHILD_SENDER_IMAGE = "senderImage"
    const val CHILD_IMAGE_URL = "imageUrl"
    const val CHILD_CHANNEL_ID = "channelId"
    const val CHILD_CREATED_AT = "createdAT"
    const val CHILD_READ = "read"

    // Поля для пользователей
    const val CHILD_NAME = "name"
    const val CHILD_EMAIL = "email"
    const val CHILD_PHONE = "phone"
    const val CHILD_USERNAME = "userName"
    const val CHILD_PHOTO_URL = "photoUrl"
    const val CHILD_ONLINE = "online"
    const val CHILD_LAST_SEEN = "lastSeen"
    const val CHILD_UID = "uid"

    // Поля для каналов/чатов
    const val CHILD_PARTICIPANTS = "participants"
    const val CHILD_LAST_MESSAGE = "lastMessage"
    const val CHILD_LAST_MESSAGE_TIME = "lastMessageTime"
    const val CHILD_TYPE = "type"  // "private" или "group"
}