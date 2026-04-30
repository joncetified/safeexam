package com.example.elearning.ui.messages

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentMessagesBinding
import com.example.elearning.ui.common.applyBadgeStyle
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.showEmptyState

class MessagesFragment : Fragment(R.layout.fragment_messages) {

    private var _binding: FragmentMessagesBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMessagesBinding.bind(view)

        val messages = repository.getMessages()
        val unreadCount = messages.sumOf { it.unreadCount }
        binding.messageSummaryLabel.text =
            "$unreadCount pesan belum dibaca | thread guru dan group class sudah dipetakan sebagai inbox mobile."

        if (messages.isEmpty()) {
            binding.messageContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.messageContainer.removeAllViews()
        messages.forEach { thread ->
            val itemView = binding.messageContainer.inflate(layoutInflater, R.layout.item_message_card)
            itemView.findViewById<TextView>(R.id.messageSender).text = thread.sender
            itemView.findViewById<TextView>(R.id.messageTime).text = thread.sentAt
            itemView.findViewById<TextView>(R.id.messageCourse).text = thread.relatedCourse
            itemView.findViewById<TextView>(R.id.messagePreview).text = thread.preview
            itemView.findViewById<TextView>(R.id.messageUnread).apply {
                text = if (thread.unreadCount > 0) {
                    "${thread.unreadCount} belum dibaca"
                } else {
                    "Sudah dibaca"
                }
                if (thread.unreadCount > 0) {
                    applyBadgeStyle(R.color.status_info, R.color.status_info_text)
                } else {
                    applyBadgeStyle(R.color.status_success, R.color.status_success_text)
                }
            }
            binding.messageContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
