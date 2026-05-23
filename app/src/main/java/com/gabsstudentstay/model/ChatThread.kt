package com.gabsstudentstay.model

import com.google.firebase.Timestamp

data class ChatThread(
    val id: String = "",
    val participants: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val roomTitle: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Timestamp? = null,
    val lastSenderId: String = ""
)