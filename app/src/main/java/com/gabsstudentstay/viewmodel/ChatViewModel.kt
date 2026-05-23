package com.gabsstudentstay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabsstudentstay.model.ChatMessage
import com.gabsstudentstay.model.ChatThread
import com.gabsstudentstay.util.Constants
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _threads = MutableLiveData<List<ChatThread>>()
    val threads: LiveData<List<ChatThread>> = _threads

    private val _sending = MutableLiveData(false)
    val sending: LiveData<Boolean> = _sending

    private var msgListener: ListenerRegistration? = null
    private var threadListener: ListenerRegistration? = null

    fun buildChatId(uid1: String, uid2: String): String =
        listOf(uid1, uid2).sorted().joinToString("_")

    fun observeMessages(chatId: String) {
        msgListener?.remove()
        msgListener = db.collection(Constants.COLLECTION_CHATS)
            .document(chatId)
            .collection(Constants.COLLECTION_MESSAGES)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                _messages.value = snap?.documents?.mapNotNull {
                    it.toObject(ChatMessage::class.java)?.copy(id = it.id)
                } ?: emptyList()
            }
    }

    fun observeMyThreads() {
        val uid = auth.currentUser?.uid ?: return
        threadListener?.remove()
        threadListener = db.collection(Constants.COLLECTION_CHATS)
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                _threads.value = snap?.documents?.mapNotNull {
                    it.toObject(ChatThread::class.java)?.copy(id = it.id)
                } ?: emptyList()
            }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        senderName: String,
        otherUserId: String,
        otherUserName: String,
        roomTitle: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        if (text.isBlank()) return
        _sending.value = true

        viewModelScope.launch {
            try {
                val now = Timestamp.now()
                db.collection(Constants.COLLECTION_CHATS)
                    .document(chatId)
                    .collection(Constants.COLLECTION_MESSAGES)
                    .add(ChatMessage(
                        senderId   = uid,
                        senderName = senderName,
                        text       = text,
                        timestamp  = now
                    )).await()

                // Update thread so provider inbox shows latest message
                db.collection(Constants.COLLECTION_CHATS)
                    .document(chatId)
                    .set(mapOf(
                        "id"               to chatId,
                        "participants"     to listOf(uid, otherUserId),
                        "participantNames" to mapOf(uid to senderName, otherUserId to otherUserName),
                        "roomTitle"        to roomTitle,
                        "lastMessage"      to text,
                        "lastMessageTime"  to now,
                        "lastSenderId"     to uid
                    ), com.google.firebase.firestore.SetOptions.merge()).await()

            } catch (_: Exception) {
            } finally {
                _sending.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        msgListener?.remove()
        threadListener?.remove()
    }
}