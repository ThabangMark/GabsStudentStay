
package com.gabsstudentstay.ui.provider

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.databinding.ActivityAddRoomBinding
import com.gabsstudentstay.model.Room
import com.gabsstudentstay.repository.RoomRepository
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddRoomActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddRoomBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val roomRepo = RoomRepository()

    private val areas = listOf(
        "Block 8", "G-West", "Broadhurst",
        "Phakalane", "Mogoditshane", "Block 9",
        "Block 6", "Other"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivBack.setOnClickListener { finish() }
        authViewModel.loadCurrentUser()

        // Populate area spinner
        binding.spinnerArea.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            areas
        )

        binding.btnPostRoom.setOnClickListener {
            val title       = binding.etTitle.text.toString().trim()
            val priceStr    = binding.etPrice.text.toString().trim()
            val depositStr  = binding.etDeposit.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val phone       = binding.etPhone.text.toString().trim()
            val latStr      = binding.etLatitude.text.toString().trim()
            val lngStr      = binding.etLongitude.text.toString().trim()

            if (title.isEmpty() || priceStr.isEmpty() || depositStr.isEmpty()) {
                Toast.makeText(this, "Fill in all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val type = when (binding.rgRoomType.checkedRadioButtonId) {
                binding.rbStudio.id -> "Studio"
                binding.rbSingle.id -> "Single"
                binding.rb2Bed.id   -> "2-Bed"
                else                -> "Studio"
            }

            val amenities = mutableListOf<String>()
            if (binding.cbWifi.isChecked)      amenities.add("WiFi")
            if (binding.cbWater.isChecked)     amenities.add("Water")
            if (binding.cbSecurity.isChecked)  amenities.add("Security")
            if (binding.cbKitchen.isChecked)   amenities.add("Kitchen")
            if (binding.cbFurnished.isChecked) amenities.add("Furnished")
            if (binding.cbParking.isChecked)   amenities.add("Parking")

            val uid  = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener
            val user = authViewModel.currentUser.value

            val room = Room(
                title        = title,
                type         = type,
                area         = areas[binding.spinnerArea.selectedItemPosition],
                price        = priceStr.toIntOrNull() ?: 0,
                deposit      = depositStr.toIntOrNull() ?: 0,
                description  = description,
                amenities    = amenities,
                landlordId   = uid,
                landlordName = user?.fullName ?: "",
                landlordPhone= phone,
                latitude     = latStr.toDoubleOrNull() ?: -24.6588,
                longitude    = lngStr.toDoubleOrNull() ?: 25.9077,
                status       = Constants.STATUS_AVAILABLE,
                postedAt     = Timestamp.now()
            )
            postRoom(room)
        }
    }

    private fun postRoom(room: Room) {
        binding.btnPostRoom.isEnabled = false
        binding.btnPostRoom.text = "Posting…"
        CoroutineScope(Dispatchers.IO).launch {
            try {
                roomRepo.addRoom(room)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AddRoomActivity,
                        "Room posted! Students will be notified.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnPostRoom.isEnabled = true
                    binding.btnPostRoom.text = "Post Room"
                    Toast.makeText(
                        this@AddRoomActivity,
                        e.message ?: "Failed to post",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
