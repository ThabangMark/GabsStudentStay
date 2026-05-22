
package com.gabsstudentstay.model

import com.google.firebase.Timestamp

data class Booking(
    val id             : String     = "",
    val roomId         : String     = "",
    val studentId      : String     = "",
    val studentName    : String     = "",
    val landlordId     : String     = "",
    val roomTitle      : String     = "",
    val depositAmount  : Int        = 0,
    val paymentMethod  : String     = "",
    val mobileNumber   : String     = "",   // ← new field
    val referenceNumber: String     = "",
    val status         : String     = "pending",
    val paidAt         : Timestamp? = null
)
