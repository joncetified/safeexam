package com.example.elearning.ui.tasks

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.data.model.AssignmentStatus
import com.example.elearning.databinding.FragmentAssignmentsBinding
import com.example.elearning.ui.common.applyBadgeStyle
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.showEmptyState

class AssignmentsFragment : Fragment(R.layout.fragment_assignments) {

    private var _binding: FragmentAssignmentsBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAssignmentsBinding.bind(view)

        val assignments = repository.getAssignments()
        val pendingCount = assignments.count {
            it.status == AssignmentStatus.DUE_SOON || it.status == AssignmentStatus.NEEDS_SUBMISSION
        }
        binding.assignmentSummaryLabel.text =
            "$pendingCount tugas perlu perhatian | semua item sudah dipetakan ke status submit dan feedback."

        if (assignments.isEmpty()) {
            binding.assignmentContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.assignmentContainer.removeAllViews()
        assignments.forEach { assignment ->
            val itemView = binding.assignmentContainer.inflate(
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
            binding.assignmentContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
