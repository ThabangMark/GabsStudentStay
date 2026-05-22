package com.gabsstudentstay.model

import com.google.firebase.Timestamp

data class Room(
    val id: String = "",
    val title: String = "",
    val type: String = "",
    val area: String = "",
    val price: Int = 0,
    val deposit: Int = 0,
    val amenities: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val status: String = "available",
    val landlordId: String = "",
    val landlordName: String = "",
    val landlordPhone: String = "",
    val latitude: Double = -24.6588,
    val longitude: Double = 25.9077,
    val description: String = "",
    val availableFrom: Timestamp? = null,
    val postedAt: Timestamp? = null
)