package com.example.elearning.ui.courses

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.data.model.Course
import com.example.elearning.databinding.FragmentCourseDetailBinding
import com.example.elearning.ui.common.applyBadgeStyle
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.showEmptyState

class CourseDetailFragment : Fragment(R.layout.fragment_course_detail) {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCourseDetailBinding.bind(view)

        val courseId = requireArguments().getString("courseId").orEmpty()
        val course = repository.getCourse(courseId)
        if (course == null) {
            findNavController().popBackStack()
            return
        }

        binding.courseTitleLabel.text = course.title
        binding.courseTeacherLabel.text = "${course.teacher} | ${course.schedule}"
        binding.courseDescriptionLabel.text = course.description

        renderResources(course)
        renderGrades(course)
        renderAnnouncements(course)
    }

    private fun renderResources(course: Course) {
        if (course.resources.isEmpty()) {
            binding.resourceContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.resourceContainer.removeAllViews()
        course.resources.forEach { resource ->
            val itemView = binding.resourceContainer.inflate(layoutInflater, R.layout.item_resource_card)
            itemView.findViewById<ImageView>(R.id.resourceIcon).setImageResource(resource.iconRes)
            itemView.findViewById<TextView>(R.id.resourceTitle).text =
                "${resource.title} | ${resource.type}"
            itemView.findViewById<TextView>(R.id.resourceMeta).text = resource.meta
            binding.resourceContainer.addView(itemView)
        }
    }

    private fun renderGrades(course: Course) {
        if (course.gradeItems.isEmpty()) {
            binding.gradeContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.gradeContainer.removeAllViews()
        course.gradeItems.forEach { gradeItem ->
            val itemView = binding.gradeContainer.inflate(layoutInflater, R.layout.item_system_card)
            itemView.findViewById<TextView>(R.id.systemTitle).text = gradeItem.title
            itemView.findViewById<TextView>(R.id.systemDescription).text =
                "Bobot penilaian ${gradeItem.weight}"
            itemView.findViewById<TextView>(R.id.systemEndpoint).text =
                "Nilai saat ini ${gradeItem.value}"
            itemView.findViewById<TextView>(R.id.systemStatus).apply {
                text = "Tersinkron"
                applyBadgeStyle(R.color.status_success, R.color.status_success_text)
            }
            binding.gradeContainer.addView(itemView)
        }
    }

    private fun renderAnnouncements(course: Course) {
        if (course.announcements.isEmpty()) {
            binding.announcementContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.announcementContainer.removeAllViews()
        course.announcements.forEach { announcement ->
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
