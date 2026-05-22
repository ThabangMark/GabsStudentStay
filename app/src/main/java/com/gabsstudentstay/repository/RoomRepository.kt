
package com.gabsstudentstay.repository

import com.gabsstudentstay.model.Room
import com.gabsstudentstay.util.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RoomRepository {

    private val db = FirebaseFirestore.getInstance()
    private val roomsRef = db.collection(Constants.COLLECTION_ROOMS)

    /** Real-time stream — any new room posted appears instantly */
    fun observeRooms(): Flow<List<Room>> = callbackFlow {
        val reg: ListenerRegistration = roomsRef
            .orderBy("postedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val rooms = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Room::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(rooms)
            }
        awaitClose { reg.remove() }
    }

    fun observeFilteredRooms(area: String? = null, type: String? = null): Flow<List<Room>> = callbackFlow {
        var query: Query = roomsRef.orderBy("postedAt", Query.Direction.DESCENDING)
        if (!area.isNullOrBlank()) query = query.whereEqualTo("area", area)
        if (!type.isNullOrBlank()) query = query.whereEqualTo("type", type)
        val reg = query.addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val rooms = snapshot?.documents?.mapNotNull {
                it.toObject(Room::class.java)?.copy(id = it.id)
            } ?: emptyList()
            trySend(rooms)
        }
        awaitClose { reg.remove() }
    }

    suspend fun getRoomById(roomId: String): Room? {
        return try {
            val doc = roomsRef.document(roomId).get().await()
            doc.toObject(Room::class.java)?.copy(id = doc.id)
        } catch (e: Exception) { null }
    }

    suspend fun addRoom(room: Room): String {
        val ref = roomsRef.add(room).await()
        return ref.id
    }

    suspend fun updateRoomStatus(roomId: String, status: String) {
        roomsRef.document(roomId).update("status", status).await()
    }

    suspend fun deleteRoom(roomId: String) {
        roomsRef.document(roomId).delete().await()
    }
}
