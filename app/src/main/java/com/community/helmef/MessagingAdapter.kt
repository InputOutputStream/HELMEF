package com.community.helmef

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.community.helmef.Constants.RECEIVE_ID
import com.community.helmef.Constants.SEND_ID
import com.community.helmef.databinding.MessageItemBinding


class MessagingAdapter: RecyclerView.Adapter<MessagingAdapter.MessageViewHolder>() {

    var messagesList = mutableListOf<Message>()

    inner class MessageViewHolder(val binding: MessageItemBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    messagesList.removeAt(bindingAdapterPosition)
                    notifyItemRemoved(bindingAdapterPosition)
                }
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = MessageItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MessageViewHolder(binding)
    }


    override fun getItemCount(): Int {
        return messagesList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val currentMessage = messagesList[position]
        with(holder.binding) {
            when (currentMessage.id) {
                SEND_ID -> {
                    tvMessage.text = currentMessage.message
                    tvMessage.visibility = View.VISIBLE
                    tvBotMessage.visibility = View.GONE
                }
                RECEIVE_ID -> {
                    tvBotMessage.text = currentMessage.message
                    tvBotMessage.visibility = View.VISIBLE
                    tvMessage.visibility = View.GONE
                }
                else -> {
                    tvMessage.visibility = View.GONE
                    tvBotMessage.visibility = View.GONE
                }
            }
        }
    }


    fun insertMessage(message: Message) {
        this.messagesList.add(message)
        notifyItemInserted(messagesList.size)
    }

}