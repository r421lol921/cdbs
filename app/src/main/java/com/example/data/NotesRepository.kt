package com.example.data

import kotlinx.coroutines.flow.Flow

class NotesRepository(private val dao: NotesDao) {
    val allChats: Flow<List<Chat>> = dao.getAllChats()

    fun getChatById(chatId: Int): Flow<Chat?> = dao.getChatById(chatId)

    fun getMessagesForChat(chatId: Int): Flow<List<NoteMessage>> = dao.getMessagesForChat(chatId)

    suspend fun insertMessageAndRefreshChat(chat: Chat, content: String, senderId: String? = null, isSticker: Boolean = false, replyToId: String? = null) {
        val msg = NoteMessage(chatId = chat.id, content = content, senderId = senderId, isSticker = isSticker, replyToId = replyToId)
        dao.insertMessage(msg)
        val updatedChat = chat.copy(
            lastMessage = if (isSticker) "Sticker" else content,
            lastMessageTimestamp = msg.timestamp
        )
        dao.updateChat(updatedChat)
    }

    suspend fun insertChat(name: String, isVerified: Boolean = false, isPinned: Boolean = false, memberCount: Int = 0): Long {
        return dao.insertChat(Chat(name = name, isVerified = isVerified, isPinned = isPinned, memberCount = memberCount))
    }

    suspend fun addMessageWithFirebaseId(chatId: Int, content: String, timestamp: Long, firebaseId: String, isSticker: Boolean = false, replyToId: String? = null, senderId: String? = null) {
        val msg = NoteMessage(chatId = chatId, content = content, timestamp = timestamp, firebaseId = firebaseId, isSticker = isSticker, replyToId = replyToId, senderId = senderId)
        dao.insertMessage(msg)
    }

    suspend fun updateChat(chat: Chat) {
        dao.updateChat(chat)
    }

    suspend fun deleteMessageByFirebaseId(firebaseId: String) {
        dao.deleteMessageByFirebaseId(firebaseId)
    }

    suspend fun deleteChat(chatId: Int) {
        dao.deleteChatById(chatId)
        dao.deleteMessagesByChatId(chatId)
    }
}
