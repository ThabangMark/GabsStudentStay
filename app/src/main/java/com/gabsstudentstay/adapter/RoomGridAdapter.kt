
package com.gabsstudentstay.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.ItemRoomCardBinding
import com.gabsstudentstay.model.Room
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.util.DistanceHelper

class RoomGridAdapter(
    private val onClick: (Room) -> Unit
) : ListAdapter<Room, RoomGridAdapter.RoomViewHolder>(DIFF) {

    private val cardColors = listOf(
        "#C8E6C9", "#FFCDD2", "#D1C4E9",
        "#FFF9C4", "#BBDEFB", "#B2DFDB"
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(getItem(position), cardColors[position % cardColors.size])
    }

    inner class RoomViewHolder(private val b: ItemRoomCardBinding)
        : RecyclerView.ViewHolder(b.root) {

        fun bind(room: Room, bgColor: String) {
            b.tvRoomTitle.text  = "${room.type} · ${room.area}"
            b.tvAmenities.text  = room.amenities.take(3).joinToString(" · ")
            b.tvPrice.text      = "P${room.price.fmt()}"

            val dist = DistanceHelper.distanceFromBac(room.latitude, room.longitude)
            b.tvDistance.text   = DistanceHelper.formatDistance(dist)

            if (room.status == Constants.STATUS_AVAILABLE) {
                b.tvStatus.text = "Avail."
                b.tvStatus.setBackgroundResource(R.drawable.bg_status_available)
            } else {
                b.tvStatus.text = "Reserved"
                b.tvStatus.setBackgroundResource(R.drawable.bg_status_reserved)
            }

            if (room.imageUrls.isNotEmpty()) {
                Glide.with(b.ivRoomImage).load(room.imageUrls.first())
                    .centerCrop().into(b.ivRoomImage)
            } else {
                b.ivRoomImage.setImageDrawable(null)
                b.ivRoomImage.setBackgroundColor(Color.parseColor(bgColor))
            }
            b.root.setOnClickListener { onClick(room) }
        }

        private fun Int.fmt(): String =
            if (this >= 1000) "${this/1000},${String.format("%03d", this%1000)}"
            else toString()
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Room>() {
            override fun areItemsTheSame(a: Room, b: Room) = a.id == b.id
            override fun areContentsTheSame(a: Room, b: Room) = a == b
        }
    }
}
