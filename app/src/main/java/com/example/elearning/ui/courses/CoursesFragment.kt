package com.example.elearning.ui.courses

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentCoursesBinding
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.showEmptyState
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

class CoursesFragment : Fragment(R.layout.fragment_courses) {

    private var _binding: FragmentCoursesBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCoursesBinding.bind(view)

        val courses = repository.getCourses()
        val averageProgress = courses.map { it.progress }.average().toInt()
        binding.courseSummaryLabel.text =
            "${courses.size} kursus aktif | rata-rata progres $averageProgress% | sinkron dengan struktur materi, nilai, dan pengumuman."

        if (courses.isEmpty()) {
            binding.courseContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.courseContainer.removeAllViews()
        courses.forEach { course ->
            val itemView = binding.courseContainer.inflate(layoutInflater, R.layout.item_course_card)
            val card = itemView as MaterialCardView
            itemView.findViewById<TextView>(R.id.courseTitle).text = course.title
            itemView.findViewById<TextView>(R.id.courseTeacher).text = course.teacher
            itemView.findViewById<TextView>(R.id.courseMeta).text =
                "${course.schedule} | ${course.activeStudents} siswa | nilai ${course.currentGrade}"
            itemView.findViewById<TextView>(R.id.courseProgressLabel).text =
                "Progress belajar ${course.progress}% | ${course.resourceCount} materi"
            itemView.findViewById<LinearProgressIndicator>(R.id.courseProgress).progress = course.progress
            card.setOnClickListener {
                findNavController().navigate(
                    R.id.courseDetailFragment,
                    Bundle().apply { putString("courseId", course.id) },
                )
            }
            binding.courseContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
