package com.gabsstudentstay.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gabsstudentstay.databinding.ItemChatThreadBinding
import com.gabsstudentstay.model.ChatThread
import java.text.SimpleDateFormat
import java.util.Locale

class ChatThreadAdapter(
    private val myUid: String,
    private val onClick: (ChatThread) -> Unit
) : ListAdapter<ChatThread, ChatThreadAdapter.ThreadViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThreadViewHolder {
        val b = ItemChatThreadBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ThreadViewHolder(b)
    }

    override fun onBindViewHolder(holder: ThreadViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class ThreadViewHolder(private val b: ItemChatThreadBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(thread: ChatThread) {
            // Show the other person's name
            val otherName = thread.participantNames
                .filterKeys { it != myUid }
                .values.firstOrNull() ?: "Student"

            b.tvThreadName.text    = otherName
            b.tvThreadRoom.text    = thread.roomTitle
            b.tvLastMessage.text   = thread.lastMessage
            b.tvThreadTime.text    = thread.lastMessageTime?.toDate()?.let {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
            } ?: ""

            b.root.setOnClickListener { onClick(thread) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ChatThread>() {
            override fun areItemsTheSame(a: ChatThread, b: ChatThread) = a.id == b.id
            override fun areContentsTheSame(a: ChatThread, b: ChatThread) = a == b
        }
    }
}