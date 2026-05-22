
package com.gabsstudentstay.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.ItemChatMessageBinding
import com.gabsstudentstay.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Locale

class ChatAdapter(private val myUid: String) :
    ListAdapter<ChatMessage, ChatAdapter.MsgViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MsgViewHolder {
        val b = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MsgViewHolder(b)
    }

    override fun onBindViewHolder(holder: MsgViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class MsgViewHolder(private val b: ItemChatMessageBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(msg: ChatMessage) {
            b.tvMessage.text = msg.text
            b.tvTime.text    = msg.timestamp?.toDate()?.let {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
            } ?: ""

            val isMine = msg.senderId == myUid
            val lp = b.tvMessage.layoutParams as LinearLayout.LayoutParams

            if (isMine) {
                lp.gravity = Gravity.END
                b.tvMessage.setBackgroundResource(R.drawable.bg_bubble_mine)
                b.tvTime.gravity = Gravity.END
            } else {
                lp.gravity = Gravity.START
                b.tvMessage.setBackgroundResource(R.drawable.bg_bubble_other)
                b.tvTime.gravity = Gravity.START
            }
            b.tvMessage.layoutParams = lp
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ChatMessage>() {
            override fun areItemsTheSame(a: ChatMessage, b: ChatMessage) = a.id == b.id
            override fun areContentsTheSame(a: ChatMessage, b: ChatMessage) = a == b
        }
    }
}
