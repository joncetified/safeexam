package com.example.elearning.ui.calendar

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentCalendarBinding
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.showEmptyState

class CalendarFragment : Fragment(R.layout.fragment_calendar) {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCalendarBinding.bind(view)

        val events = repository.getCalendarEvents()
        binding.calendarSummaryLabel.text =
            "${events.size} agenda akademik tersedia | deadline dan sesi live class sudah masuk satu alur."

        if (events.isEmpty()) {
            binding.calendarContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.calendarContainer.removeAllViews()
        events.forEach { event ->
            val itemView = binding.calendarContainer.inflate(layoutInflater, R.layout.item_event_card)
            itemView.findViewById<TextView>(R.id.eventType).text = event.type
            itemView.findViewById<TextView>(R.id.eventTitle).text = event.title
            itemView.findViewById<TextView>(R.id.eventTime).text = event.dateTime
            itemView.findViewById<TextView>(R.id.eventLocation).text = event.location
            binding.calendarContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
