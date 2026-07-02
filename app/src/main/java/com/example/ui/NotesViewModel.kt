package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Chat
import com.example.data.NoteMessage
import com.example.data.NotesRepository
import com.example.data.FirebaseManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    
    val allChats: StateFlow<List<Chat>> = repository.allChats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
    init {
        initDataIfNeeded()
        startFirebaseSync()
    }

    private fun startFirebaseSync() {
        viewModelScope.launch {
            FirebaseManager.channelsRef?.keepSynced(true) // Just to trigger init
            
            // Note: We removed the automatic Firebase discoverChannels sync to local chats.
            // This prevents random/unjoined channels from cluttering the user's main chat list.
            
            launch {
                FirebaseManager.allMessages.collect { messages ->
                    for (remoteMsg in messages) {
                        val localChat = repository.allChats.firstOrNull()?.find { it.name == remoteMsg.chatId }
                        if (localChat != null) {
                            val localMessages = repository.getMessagesForChat(localChat.id).firstOrNull() ?: emptyList()
                            val matchingLocalMsg = localMessages.find { it.firebaseId == remoteMsg.id }
                            if (matchingLocalMsg == null) {
                                repository.addMessageWithFirebaseId(
                                    chatId = localChat.id,
                                    content = remoteMsg.content,
                                    timestamp = remoteMsg.timestamp,
                                    firebaseId = remoteMsg.id,
                                    isSticker = remoteMsg.isSticker,
                                    replyToId = remoteMsg.replyToId,
                                    senderId = remoteMsg.senderId
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    fun joinOrCreateChat(name: String, memberCount: Int, onJoined: (Int) -> Unit) {
        viewModelScope.launch {
            val localChats = repository.allChats.firstOrNull() ?: emptyList()
            val existing = localChats.find { it.name.equals(name, ignoreCase = true) }
            if (existing != null) {
                onJoined(existing.id)
            } else {
                val newId = repository.insertChat(name = name, memberCount = memberCount)
                onJoined(newId.toInt())
            }
        }
    }

    fun deleteChat(chatId: Int) {
        viewModelScope.launch {
            repository.deleteChat(chatId)
        }
    }
    
    fun getMessagesForChat(chatId: Int): StateFlow<List<NoteMessage>> {
        return repository.getMessagesForChat(chatId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
    
    fun getChatById(chatId: Int): StateFlow<Chat?> {
        return repository.getChatById(chatId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun sendMessage(chat: Chat, content: String, isSticker: Boolean = false, replyToId: String? = null) {
        val currentUser = com.example.data.AuthState.currentUser?.id ?: "anonymous"
        FirebaseManager.sendMessage(chat.name, content, currentUser, isSticker, replyToId)
        
        viewModelScope.launch {
            repository.insertMessageAndRefreshChat(chat, content, currentUser, isSticker, replyToId)
        }
    }
    
    fun createChat(name: String, onCreated: (Int) -> Unit = {}) {
        val currentUser = com.example.data.AuthState.currentUser?.id ?: "anonymous"
        FirebaseManager.createChannel(name, currentUser)
        viewModelScope.launch {
            val newId = repository.insertChat(name = name)
            onCreated(newId.toInt())
        }
    }

    fun deleteMessage(firebaseId: String?) {
        if (firebaseId != null) {
            FirebaseManager.deleteMessage(firebaseId)
            viewModelScope.launch {
                repository.deleteMessageByFirebaseId(firebaseId)
            }
        }
    }

    fun initDataIfNeeded() {}
}

class NotesViewModelFactory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
