
package com.gabsstudentstay.util

object Constants {
    // Firestore collections
    const val COLLECTION_ROOMS    = "rooms"
    const val COLLECTION_USERS    = "users"
    const val COLLECTION_BOOKINGS = "bookings"
    const val COLLECTION_CHATS    = "chats"
    const val COLLECTION_MESSAGES = "messages"

    // Intent extras
    const val EXTRA_ROOM_ID        = "room_id"
    const val EXTRA_BOOKING_ID     = "booking_id"
    const val EXTRA_CHAT_ID        = "chat_id"
    const val EXTRA_OTHER_USER_ID  = "other_user_id"
    const val EXTRA_OTHER_USER_NAME= "other_user_name"
    const val EXTRA_ROOM_TITLE     = "room_title"

    // Notification channels
    const val CHANNEL_NEW_ROOM = "new_room_match"
    const val CHANNEL_CHAT     = "chat_messages"
    const val CHANNEL_DEPOSIT  = "deposit_updates"

    // BAC location (Gaborone)
    const val BAC_LAT = -24.6550
    const val BAC_LNG = 25.9120

    // Roles
    const val ROLE_STUDENT  = "student"
    const val ROLE_PROVIDER = "provider"

    // Room status
    const val STATUS_AVAILABLE = "available"
    const val STATUS_RESERVED  = "reserved"
}
