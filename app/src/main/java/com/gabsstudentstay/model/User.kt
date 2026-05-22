package com.gabsstudentstay.model

data class User(
    val uid: String = "",
    val fullName: String = "",
    val studentId: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "student",
    val preferredAreas: List<String> = emptyList(),
    val preferredRoomTypes: List<String> = emptyList(),
    val budgetMax: Int = 2000,
    val alertEnabled: Boolean = true,
    val fcmToken: String = ""
)