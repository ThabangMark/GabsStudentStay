
package com.gabsstudentstay.repository

import com.gabsstudentstay.model.Booking
import com.gabsstudentstay.model.User
import com.gabsstudentstay.util.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    val currentUid get() = auth.currentUser?.uid

    suspend fun register(email: String, password: String): String {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        return result.user!!.uid
    }

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    fun logout() = auth.signOut()

    suspend fun saveUser(user: User) {
        db.collection(Constants.COLLECTION_USERS)
            .document(user.uid).set(user).await()
    }

    suspend fun getUser(uid: String): User? {
        return try {
            val doc = db.collection(Constants.COLLECTION_USERS).document(uid).get().await()
            doc.toObject(User::class.java)
        } catch (e: Exception) { null }
    }

    suspend fun saveBooking(booking: Booking): String {
        val ref = db.collection(Constants.COLLECTION_BOOKINGS).add(booking).await()
        return ref.id
    }

    suspend fun getMyBookings(): List<Booking> {
        val uid = currentUid ?: return emptyList()
        return try {
            db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("studentId", uid).get().await()
                .documents.mapNotNull {
                    it.toObject(Booking::class.java)?.copy(id = it.id)
                }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getProviderBookings(): List<Booking> {
        val uid = currentUid ?: return emptyList()
        return try {
            db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("landlordId", uid).get().await()
                .documents.mapNotNull {
                    it.toObject(Booking::class.java)?.copy(id = it.id)
                }
        } catch (e: Exception) { emptyList() }
    }
}
