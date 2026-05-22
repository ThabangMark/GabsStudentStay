package com.gabsstudentstay.util

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

object DataSeeder {

    private val areas = listOf(
        "Block 6", "Block 8", "Gaborone West", "Old Naledi",
        "Tlokweng", "Mogoditshane", "Phakalane", "Game City"
    )

    private val types = listOf(
        "Single Room", "Double Room", "Bachelor Flat",
        "Ensuite", "Shared House"
    )

    private val amenitiesList = listOf(
        listOf("Water", "Electricity", "WiFi"),
        listOf("Water", "Electricity"),
        listOf("Water", "Electricity", "WiFi", "Parking"),
        listOf("Water", "Electricity", "Security"),
        listOf("Water", "Electricity", "WiFi", "Kitchen")
    )

    private val descriptions = listOf(
        "Water and electricity included. Close to public transport.",
        "Quiet neighbourhood, secure yard. Ideal for students.",
        "Furnished room available immediately. WiFi included.",
        "Spacious and clean. Shared kitchen and bathroom.",
        "Walking distance from BAC campus. All utilities included.",
        "Modern unit with good security. Near shopping centres.",
        "Affordable and comfortable. Great for first year students.",
        "Newly renovated. All amenities included in rent.",
        "Safe and clean environment. Female students preferred.",
        "Large room with built-in wardrobe. Parking available."
    )

    private val firstNames = listOf(
        "Mpho", "Kefilwe", "Thabang", "Bontle", "Kagiso",
        "Lesego", "Onkemetse", "Gomolemo", "Boitumelo", "Kelebogile",
        "Tebogo", "Refilwe", "Neo", "Lorato", "Oratile",
        "Phenyo", "Gaone", "Laone", "Goitsemodimo", "Nthabiseng"
    )

    private val lastNames = listOf(
        "Modise", "Kgosi", "Mosweu", "Gabaake", "Setlhare",
        "Molefe", "Kelesitse", "Moatlhodi", "Ramosidi", "Ditshego",
        "Segotso", "Motlhanka", "Gabonewe", "Kehumile", "Morapedi"
    )

    private val landlordNames = listOf(
        "Mr K. Morolong", "Mrs B. Setlhare", "Mr T. Molefe",
        "Mrs O. Kelesitse", "Mr G. Ramosidi"
    )

    fun seedRooms(db: FirebaseFirestore, onComplete: (String) -> Unit) {
        val total = 50
        var done = 0
        var failed = 0

        repeat(total) { i ->
            val area      = areas[i % areas.size]
            val type      = types[i % types.size]
            val price     = 1200 + (i % 10) * 150
            val landlordIndex = i % 5

            val room = hashMapOf(
                "title"        to "$type in $area",
                "area"         to area,
                "type"         to type,
                "price"        to price,
                "deposit"      to (price / 2),
                "description"  to descriptions[i % descriptions.size],
                "status"       to Constants.STATUS_AVAILABLE,
                "landlordId"   to "landlord_$landlordIndex",
                "landlordName" to landlordNames[landlordIndex],
                "landlordPhone" to "7${(6000000..7999999).random()}",
                "amenities"    to amenitiesList[i % amenitiesList.size],
                "imageUrls"    to emptyList<String>(),
                "latitude"     to (-24.6282 + (i % 10) * 0.005),
                "longitude"    to (25.9231 + (i % 10) * 0.005),
                "postedAt"     to Timestamp.now()
            )

            db.collection(Constants.COLLECTION_ROOMS)
                .add(room)
                .addOnSuccessListener { docRef ->
                    // Update the document with its own ID
                    docRef.update("id", docRef.id)
                    done++
                    if (done + failed == total) {
                        onComplete("Rooms seeded! $done success, $failed failed.")
                    }
                }
                .addOnFailureListener { e ->
                    failed++
                    if (done + failed == total) {
                        onComplete("Rooms done with errors. $done success, $failed failed: ${e.message}")
                    }
                }
        }
    }

    fun seedStudents(db: FirebaseFirestore, onComplete: (String) -> Unit) {
        val total = 50
        var done = 0
        var failed = 0

        repeat(total) { i ->
            val firstName = firstNames[i % firstNames.size]
            val lastName  = lastNames[i % lastNames.size]
            val fullName  = "$firstName $lastName"
            val studentId = "BAC${220000 + i}"
            val email     = "${firstName.lowercase()}${i + 1}@bac.ac.bw"

            val student = hashMapOf(
                "uid"                to "student_uid_$i",
                "fullName"           to fullName,
                "studentId"          to studentId,
                "email"              to email,
                "phone"              to "7${(6000000..7999999).random()}",
                "role"               to Constants.ROLE_STUDENT,
                "preferredAreas"     to listOf(areas[i % areas.size]),
                "preferredRoomTypes" to listOf(types[i % types.size]),
                "budgetMax"          to (1500 + (i % 5) * 200),
                "alertEnabled"       to true,
                "fcmToken"           to ""
            )

            db.collection(Constants.COLLECTION_USERS)
                .document("student_uid_$i")
                .set(student)
                .addOnSuccessListener {
                    done++
                    if (done + failed == total) {
                        onComplete("Students seeded! $done success, $failed failed.")
                    }
                }
                .addOnFailureListener { e ->
                    failed++
                    if (done + failed == total) {
                        onComplete("Students done with errors. $done success, $failed failed: ${e.message}")
                    }
                }
        }
    }
}