package com.nicopretorius.mailclient.ui.inbox

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nicopretorius.mailclient.data.db.MessageEntity
import com.nicopretorius.mailclient.databinding.RowMessageBinding

class MessageAdapter : RecyclerView.Adapter<MessageAdapter.VH>() {

    private var items: List<MessageEntity> = emptyList()

    fun submit(list: List<MessageEntity>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val binding: RowMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = RowMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false)

        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val message = items[position]
        holder.binding.tvSubject.text = (if (message.unread) "• " else "") + message.subject
        holder.binding.tvFrom.text = "${message.fromName} <${message.fromEmail}>"
        holder.binding.tvSnippet.text = message.snippet
    }

    override fun getItemCount(): Int = items.size
}