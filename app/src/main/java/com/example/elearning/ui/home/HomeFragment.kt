package com.example.elearning.ui.home

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.data.model.AssignmentStatus
import com.example.elearning.data.model.PortalDestination
import com.example.elearning.databinding.FragmentHomeBinding
import com.example.elearning.ui.common.applyBadgeStyle
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.navId
import com.example.elearning.ui.common.navigateSingleTop
import com.example.elearning.ui.common.showEmptyState
import com.google.android.material.card.MaterialCardView

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        val user = repository.getCurrentUser()
        val summary = repository.getDashboardSummary()

        binding.greetingLabel.text = "Halo, ${user.fullName}"
        binding.heroTitle.text = "Semua aktivitas belajar hari ini siap dipantau."
        binding.heroSubtitle.text =
            "Kelas aktif ${user.className} | portal ${repository.getPortalConfig().platformGuess}"
        binding.courseCountLabel.text = summary.courseCount.toString()
        binding.assignmentCountLabel.text = summary.importantAssignmentCount.toString()
        binding.nextEventLabel.text = summary.nextEventLabel

        renderModules()
        renderAnnouncements()
        renderUrgentAssignments()
    }

    private fun renderModules() {
        val inflater = layoutInflater
        val modules = repository.getDashboardModules()
        binding.moduleContainer.removeAllViews()

        modules.forEach { module ->
            val itemView = binding.moduleContainer.inflate(inflater, R.layout.item_module_card)
            val card = itemView as MaterialCardView
            itemView.findViewById<ImageView>(R.id.moduleIcon).setImageResource(module.iconRes)
            itemView.findViewById<TextView>(R.id.moduleTitle).text = module.title
            itemView.findViewById<TextView>(R.id.moduleSubtitle).text = module.subtitle
            card.setOnClickListener {
                findNavController().navigateSingleTop(module.destination.navId())
            }
            binding.moduleContainer.addView(itemView)
        }
    }

    private fun renderAnnouncements() {
        val announcements = repository.getRecentAnnouncements()
        if (announcements.isEmpty()) {
            binding.announcementContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.announcementContainer.removeAllViews()
        announcements.forEach { announcement ->
            val itemView = binding.announcementContainer.inflate(
                layoutInflater,
                R.layout.item_announcement_card,
            )
            itemView.findViewById<TextView>(R.id.announcementTitle).text = announcement.title
            itemView.findViewById<TextView>(R.id.announcementMeta).text =
                "${announcement.courseName} | ${announcement.publishedAt}"
            itemView.findViewById<TextView>(R.id.announcementBody).text = announcement.body
            binding.announcementContainer.addView(itemView)
        }
    }

    private fun renderUrgentAssignments() {
        val assignments = repository.getUrgentAssignments()
        if (assignments.isEmpty()) {
            binding.urgentTaskContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.urgentTaskContainer.removeAllViews()
        assignments.forEach { assignment ->
            val itemView = binding.urgentTaskContainer.inflate(
                layoutInflater,
                R.layout.item_assignment_card,
            )
            itemView.findViewById<TextView>(R.id.assignmentCourse).text = assignment.courseName
            itemView.findViewById<TextView>(R.id.assignmentTitle).text = assignment.title
            itemView.findViewById<TextView>(R.id.assignmentDue).text = "Deadline | ${assignment.dueAt}"
            itemView.findViewById<TextView>(R.id.assignmentNote).text = assignment.note
            itemView.findViewById<TextView>(R.id.assignmentStatus).apply {
                text = assignment.status.label
                when (assignment.status) {
                    AssignmentStatus.DUE_SOON ->
                        applyBadgeStyle(R.color.status_warning, R.color.status_warning_text)

                    AssignmentStatus.NEEDS_SUBMISSION ->
                        applyBadgeStyle(R.color.status_danger, R.color.status_danger_text)

                    AssignmentStatus.SUBMITTED ->
                        applyBadgeStyle(R.color.status_info, R.color.status_info_text)

                    AssignmentStatus.GRADED ->
                        applyBadgeStyle(R.color.status_success, R.color.status_success_text)
                }
            }
            itemView.setOnClickListener {
                findNavController().navigateSingleTop(PortalDestination.ASSIGNMENTS.navId())
            }
            binding.urgentTaskContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
