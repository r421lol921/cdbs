package com.example.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class FirebaseChannel(
    val id: String = "",
    val name: String = "",
    val memberCount: Int = 0,
    val createdBy: String = ""
)

data class FirebaseMessage(
    val id: String = "",
    val chatId: String = "",
    val content: String = "",
    val senderId: String = "",
    val timestamp: Long = 0,
    val isSticker: Boolean = false,
    val replyToId: String? = null
)

object FirebaseManager {
    val database: FirebaseDatabase? by lazy {
        try {
            FirebaseDatabase.getInstance()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    val channelsRef by lazy { database?.getReference("channels") }
    val messagesRef by lazy { database?.getReference("messages") }
    
    private val _discoverChannels = MutableStateFlow<List<FirebaseChannel>>(emptyList())
    val discoverChannels: StateFlow<List<FirebaseChannel>> = _discoverChannels
    
    private val _allMessages = MutableStateFlow<List<FirebaseMessage>>(emptyList())
    val allMessages: StateFlow<List<FirebaseMessage>> = _allMessages

    init {
        channelsRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<FirebaseChannel>()
                for (child in snapshot.children) {
                    val channel = child.getValue(FirebaseChannel::class.java)
                    if (channel != null) {
                        list.add(channel.copy(id = child.key ?: ""))
                    }
                }
                _discoverChannels.value = list
            }

            override fun onCancelled(error: DatabaseError) {}
        })
        
        messagesRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<FirebaseMessage>()
                for (child in snapshot.children) {
                    val msg = child.getValue(FirebaseMessage::class.java)
                    if (msg != null) {
                        list.add(msg.copy(id = child.key ?: ""))
                    }
                }
                _allMessages.value = list
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun createChannel(name: String, createdBy: String) {
        val ref = channelsRef ?: return
        val key = ref.push().key ?: return
        val channel = FirebaseChannel(id = key, name = name, memberCount = 1, createdBy = createdBy)
        ref.child(key).setValue(channel)
    }
    
    fun sendMessage(chatId: String, content: String, senderId: String, isSticker: Boolean = false, replyToId: String? = null) {
        val ref = messagesRef ?: return
        val key = ref.push().key ?: return
        val msg = FirebaseMessage(id = key, chatId = chatId, content = content, senderId = senderId, timestamp = System.currentTimeMillis(), isSticker = isSticker, replyToId = replyToId)
        ref.child(key).setValue(msg)
    }
    
    fun deleteMessage(msgId: String) {
        messagesRef?.child(msgId)?.removeValue()
    }
}
