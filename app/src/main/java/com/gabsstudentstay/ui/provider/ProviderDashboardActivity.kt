package com.gabsstudentstay.ui.provider

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.gabsstudentstay.adapter.ChatThreadAdapter
import com.gabsstudentstay.adapter.RoomGridAdapter
import com.gabsstudentstay.databinding.ActivityProviderDashboardBinding
import com.gabsstudentstay.ui.auth.LoginActivity
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.ui.landlord.AddRoomActivity
import com.gabsstudentstay.ui.shared.ChatActivity
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.gabsstudentstay.viewmodel.ChatViewModel
import com.gabsstudentstay.viewmodel.RoomViewModel
import com.google.firebase.auth.FirebaseAuth

class ProviderDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderDashboardBinding
    private val roomViewModel: RoomViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProviderDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: run { finish(); return }

        val roomAdapter = RoomGridAdapter { room ->
            val intent = Intent(this, AddRoomActivity::class.java)
            intent.putExtra(Constants.EXTRA_ROOM_ID, room.id)
            intent.putExtra("editMode", true)
            startActivity(intent)
        }

        binding.rvMyListings.layoutManager = LinearLayoutManager(this)
        binding.rvMyListings.adapter = roomAdapter

        roomViewModel.rooms.observe(this) { rooms ->
            val mine = rooms.filter { it.landlordId == uid }
            roomAdapter.submitList(mine)
            binding.tvListingCount.text = "${mine.size} active listings"
        }

        authViewModel.loadCurrentUser()
        authViewModel.currentUser.observe(this) { user ->
            binding.tvProviderName.text = user?.fullName ?: ""
            binding.tvProviderRole.text = "Property Provider"
        }

        val threadAdapter = ChatThreadAdapter(uid) { thread ->
            val otherUserId = thread.participants.firstOrNull { it != uid } ?: ""
            val otherName = thread.participantNames[otherUserId] ?: "Student"
            startActivity(
                Intent(this, ChatActivity::class.java)
                    .putExtra(Constants.EXTRA_CHAT_ID, thread.id)
                    .putExtra(Constants.EXTRA_OTHER_USER_ID, otherUserId)
                    .putExtra(Constants.EXTRA_OTHER_USER_NAME, otherName)
                    .putExtra(Constants.EXTRA_ROOM_TITLE, thread.roomTitle)
            )
        }

        binding.rvMessages.layoutManager = LinearLayoutManager(this)
        binding.rvMessages.adapter = threadAdapter

        chatViewModel.observeMyThreads()
        chatViewModel.threads.observe(this) { threads ->
            threadAdapter.submitList(threads)
            binding.tvNoMessages.visibility =
                if (threads.isEmpty()) View.VISIBLE else View.GONE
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