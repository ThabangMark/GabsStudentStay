
package com.gabsstudentstay.util

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Save token to Firestore so server can send push notifications
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update("fcmToken", token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val type = data["type"] ?: return

        when (type) {
            "new_room" -> NotificationHelper.showNewRoomNotification(
                this,
                data["roomId"] ?: "",
                data["title"]  ?: "New Room",
                data["area"]   ?: "",
                data["price"]?.toIntOrNull() ?: 0
            )
            "chat" -> NotificationHelper.showChatNotification(
                this,
                data["senderName"] ?: "Message",
                data["message"]    ?: "",
                data["chatId"]     ?: ""
            )
        }
    }
}
