package com.gabsstudentstay.ui.student

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.ActivityRoomDetailBinding
import com.gabsstudentstay.ui.shared.ChatActivity
import com.gabsstudentstay.ui.shared.DepositActivity
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.util.DistanceHelper
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.gabsstudentstay.viewmodel.RoomViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class RoomDetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityRoomDetailBinding
    private val roomViewModel: RoomViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private var gMap: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val roomId = intent.getStringExtra(Constants.EXTRA_ROOM_ID) ?: return
        binding.ivBack.setOnClickListener { finish() }

        (supportFragmentManager.findFragmentById(R.id.mapFragment) as? SupportMapFragment)
            ?.getMapAsync(this)

        // Load user first
        authViewModel.loadCurrentUser()
        roomViewModel.loadRoom(roomId)

        roomViewModel.selectedRoom.observe(this) { room ->
            room ?: return@observe

            binding.tvRoomTitle.text   = "${room.type} · ${room.area}"
            binding.tvPrice.text       = "P${room.price}/month"
            binding.tvDeposit.text     = "Deposit: P${room.deposit}"
            binding.tvAmenities.text   = room.amenities.joinToString(" · ")
            binding.tvDescription.text = room.description
            binding.tvLandlord.text    = "By ${room.landlordName}"

            val dist = DistanceHelper.distanceFromBac(room.latitude, room.longitude)
            binding.tvDistance.text = "${DistanceHelper.formatDistance(dist)} from BAC"

            if (room.imageUrls.isNotEmpty()) {
                Glide.with(this).load(room.imageUrls.first())
                    .centerCrop().into(binding.ivRoomImage)
            }

            gMap?.let { map ->
                val pos = LatLng(room.latitude, room.longitude)
                map.addMarker(MarkerOptions().position(pos).title(room.title))
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f))
            }

            // Book / Deposit button
            if (room.status == Constants.STATUS_RESERVED) {
                binding.btnBook.isEnabled = false
                binding.btnBook.text = "Reserved"
            } else {
                binding.btnBook.setOnClickListener {
                    startActivity(Intent(this, DepositActivity::class.java).apply {
                        putExtra(Constants.EXTRA_ROOM_ID,   roomId)
                        putExtra("landlordId",              room.landlordId)
                        putExtra("landlordName",            room.landlordName)
                        putExtra("roomTitle",               "${room.type} · ${room.area}")
                        putExtra("depositAmount",           room.deposit)
                    })
                }
            }

            // Chat button
            binding.btnChat.setOnClickListener {
                val myUid = authViewModel.currentUser.value?.uid
                if (myUid == null) {
                    Toast.makeText(this, "Please wait, loading user...", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val chatId = listOf(myUid, room.landlordId).sorted().joinToString("_")
                startActivity(Intent(this, ChatActivity::class.java).apply {
                    putExtra(Constants.EXTRA_CHAT_ID,         chatId)
                    putExtra(Constants.EXTRA_OTHER_USER_ID,   room.landlordId)
                    putExtra(Constants.EXTRA_OTHER_USER_NAME, room.landlordName)
                    putExtra(Constants.EXTRA_ROOM_TITLE,      "${room.type} · ${room.area}")
                    putExtra("lat", room.latitude)
                    putExtra("lng", room.longitude)
                })
            }

            // Directions
            binding.btnDirections.setOnClickListener {
                val uri = Uri.parse("google.navigation:q=${room.latitude},${room.longitude}&mode=d")
                val mapsIntent = Intent(Intent.ACTION_VIEW, uri)
                    .setPackage("com.google.android.apps.maps")
                if (mapsIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapsIntent)
                } else {
                    startActivity(Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${room.latitude},${room.longitude}")))
                }
            }
        }
    }

    override fun onMapReady(map: GoogleMap) { gMap = map }
}