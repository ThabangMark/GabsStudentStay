package com.gabsstudentstay.ui.provider

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.adapter.RoomGridAdapter
import com.gabsstudentstay.databinding.ActivityProviderDashboardBinding
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.gabsstudentstay.viewmodel.RoomViewModel
import com.gabsstudentstay.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class ProviderDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderDashboardBinding
    private val roomViewModel: RoomViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProviderDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: run { finish(); return }

        val adapter = RoomGridAdapter { room ->
            startActivity(
                Intent(this, AddRoomActivity::class.java).apply {
                    putExtra(Constants.EXTRA_ROOM_ID, room.id)
                    putExtra("editMode", true)
                }
            )
        }

        binding.rvMyListings.layoutManager = LinearLayoutManager(this)
        binding.rvMyListings.adapter = adapter

        roomViewModel.rooms.observe(this) { rooms ->
            val mine = rooms.filter { it.landlordId == uid }
            adapter.submitList(mine)
            binding.tvListingCount.text = "${mine.size} active listings"
        }

        authViewModel.loadCurrentUser()
        authViewModel.currentUser.observe(this) { user ->
            binding.tvProviderName.text = user?.fullName ?: ""
            binding.tvProviderRole.text = "Property Provider"
        }

        binding.btnAddListing.setOnClickListener {
            startActivity(Intent(this, AddRoomActivity::class.java))
        }

        binding.btnSwitchStudent.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        binding.btnSignOut.setOnClickListener {
            authViewModel.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}