package com.gabsstudentstay.ui.shared

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.gabsstudentstay.adapter.ChatAdapter
import com.gabsstudentstay.databinding.ActivityChatBinding
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.gabsstudentstay.viewmodel.ChatViewModel

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private val chatViewModel: ChatViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var chatId: String
    private lateinit var adapter: ChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        chatId = intent.getStringExtra(Constants.EXTRA_CHAT_ID) ?: run { finish(); return }
        val otherUserId = intent.getStringExtra(Constants.EXTRA_OTHER_USER_ID) ?: ""
        val otherName   = intent.getStringExtra(Constants.EXTRA_OTHER_USER_NAME) ?: "Landlord"
        val roomTitle   = intent.getStringExtra(Constants.EXTRA_ROOM_TITLE) ?: ""
        val otherLat    = intent.getDoubleExtra("lat", -24.6588)
        val otherLng    = intent.getDoubleExtra("lng", 25.9077)

        binding.tvChatName.text     = otherName
        binding.tvChatProperty.text = roomTitle
        binding.ivBack.setOnClickListener { finish() }

        binding.tvGetDirections.setOnClickListener {
            val uri = Uri.parse("google.navigation:q=$otherLat,$otherLng&mode=d")
            val mapsIntent = Intent(Intent.ACTION_VIEW, uri)
                .setPackage("com.google.android.apps.maps")
            if (mapsIntent.resolveActivity(packageManager) != null) {
                startActivity(mapsIntent)
            } else {
                startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$otherLat,$otherLng")))
            }
        }

        authViewModel.loadCurrentUser()
        authViewModel.currentUser.observe(this) { user ->
            user ?: return@observe

            adapter = ChatAdapter(user.uid)
            binding.rvMessages.layoutManager =
                LinearLayoutManager(this).apply { stackFromEnd = true }
            binding.rvMessages.adapter = adapter

            chatViewModel.observeMessages(chatId)
            chatViewModel.messages.observe(this) { msgs ->
                adapter.submitList(msgs) {
                    if (msgs.isNotEmpty())
                        binding.rvMessages.scrollToPosition(msgs.size - 1)
                }
            }

            binding.ivSend.setOnClickListener {
                val text = binding.etMessage.text.toString().trim()
                if (text.isBlank()) return@setOnClickListener
                chatViewModel.sendMessage(
                    chatId       = chatId,
                    text         = text,
                    senderName   = user.fullName,
                    otherUserId  = otherUserId,
                    otherUserName = otherName,
                    roomTitle    = roomTitle
                )
                binding.etMessage.text?.clear()
            }
        }
    }
}