
package com.gabsstudentstay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabsstudentstay.model.ChatMessage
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

    private val _sending = MutableLiveData(false)
    val sending: LiveData<Boolean> = _sending

    private var listener: ListenerRegistration? = null

    /** chatId = sorted uid pair e.g. "abc_xyz" */
    fun buildChatId(uid1: String, uid2: String): String =
        listOf(uid1, uid2).sorted().joinToString("_")

    fun observeMessages(chatId: String) {
        listener?.remove()
        listener = db.collection(Constants.COLLECTION_CHATS)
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

    fun sendMessage(chatId: String, text: String, senderName: String) {
        val uid = auth.currentUser?.uid ?: return
        _sending.value = true
        viewModelScope.launch {
            try {
                db.collection(Constants.COLLECTION_CHATS)
                    .document(chatId)
                    .collection(Constants.COLLECTION_MESSAGES)
                    .add(ChatMessage(
                        senderId   = uid,
                        senderName = senderName,
                        text       = text,
                        timestamp  = Timestamp.now()
                    )).await()
            } catch (_: Exception) {
            } finally {
                _sending.value = false
            }
        }
    }

    override fun onCleared() { super.onCleared(); listener?.remove() }
}
