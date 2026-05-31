package com.project_a

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ChatMessage(
    val text: String,
    val isBot: Boolean,
    val time: String
)

class ChatMessageAdapter(private val messages: MutableList<ChatMessage>) :
    RecyclerView.Adapter<ChatMessageAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutBot: View = itemView.findViewById(R.id.layoutBot)
        val layoutUser: View = itemView.findViewById(R.id.layoutUser)
        val tvBotMessage: TextView = itemView.findViewById(R.id.tvBotMessage)
        val tvBotTime: TextView = itemView.findViewById(R.id.tvBotTime)
        val tvUserMessage: TextView = itemView.findViewById(R.id.tvUserMessage)
        val tvUserTime: TextView = itemView.findViewById(R.id.tvUserTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        if (message.isBot) {
            holder.layoutBot.visibility = View.VISIBLE
            holder.layoutUser.visibility = View.GONE
            holder.tvBotMessage.text = message.text
            holder.tvBotTime.text = message.time
        } else {
            holder.layoutBot.visibility = View.GONE
            holder.layoutUser.visibility = View.VISIBLE
            holder.tvUserMessage.text = message.text
            holder.tvUserTime.text = message.time
        }
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
