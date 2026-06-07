package com.example.elearningapp.ui.fragments

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.MainActivity
import com.example.elearningapp.databinding.FragmentCourseDetailBinding
import com.example.elearningapp.databinding.ItemLessonBinding
import com.example.elearningapp.databinding.ItemModuleBinding
import com.example.elearningapp.databinding.ItemQuizRowBinding
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.UserProgress
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

class CourseDetailFragment : Fragment() {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var courseViewModel: CourseViewModel
    private lateinit var courseId: String

    private var currentCourse: Course? = null
    private var currentProgress: UserProgress? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            courseId = it.getString(ARG_COURSE_ID) ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { requireActivity().onBackPressed() }

        val factory = ViewModelFactory.getInstance(requireContext())
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        // Observers
        courseViewModel.getCourse(courseId).observe(viewLifecycleOwner) { course ->
            if (course != null) {
                currentCourse = course
                bindCourseDetails()
                rebuildSyllabus()
            }
        }

        courseViewModel.getProgress(courseId).observe(viewLifecycleOwner) { progress ->
            currentProgress = progress
            rebuildSyllabus()
        }

        courseViewModel.isBookmarked(courseId).observe(viewLifecycleOwner) { isBookmarked ->
            if (isBookmarked != null) {
                binding.btnBookmark.setImageResource(
                    if (isBookmarked) android.R.drawable.btn_star_big_on
                    else android.R.drawable.btn_star_big_off
                )
            }
        }

        binding.btnBookmark.setOnClickListener { courseViewModel.toggleBookmark(courseId) }
    }

    private fun bindCourseDetails() {
        val course = currentCourse ?: return
        binding.courseTitle.text = course.title
        binding.courseInstructor.text = course.instructor
        binding.courseMetadata.text = "${course.duration} | ${course.category}"
        binding.courseDescription.text = course.description

        // Custom gradient
        val startColor = if (course.id.contains("kotlin")) 0xFF6366F1.toInt() else 0xFFEC4899.toInt()
        val endColor = if (course.id.contains("kotlin")) 0xFF38BDF8.toInt() else 0xFF6366F1.toInt()
        val gd = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(startColor, endColor)
        )
        gd.cornerRadius = 24f
        binding.courseThumbnailGradient.background = gd
    }

    private fun rebuildSyllabus() {
        val course = currentCourse ?: return
        if (!isAdded) return

        binding.syllabusContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())

        for (m in course.modules) {
            // Inflate Module Header
            val moduleBinding = ItemModuleBinding.inflate(inflater, binding.syllabusContainer, false)
            moduleBinding.moduleTitle.text = m.title
            binding.syllabusContainer.addView(moduleBinding.root)

            // Inflate Lesson Sub-rows
            m.lessons.let { lessons ->
                for (lesson in lessons) {
                    val lessonBinding = ItemLessonBinding.inflate(inflater, binding.syllabusContainer, false)
                    lessonBinding.lessonTitle.text = lesson.title
                    lessonBinding.lessonDuration.text = lesson.duration

                    val isCompleted = currentProgress?.completedLessonIds?.contains(lesson.id) == true

                    if (isCompleted) {
                        lessonBinding.lessonStatus.setImageResource(android.R.drawable.checkbox_on_background)
                        lessonBinding.lessonStatus.imageTintList =
                            android.content.res.ColorStateList.valueOf(0xFF10B981.toInt())
                    } else {
                        lessonBinding.lessonStatus.setImageResource(android.R.drawable.checkbox_off_background)
                        lessonBinding.lessonStatus.imageTintList =
                            android.content.res.ColorStateList.valueOf(0xFF475569.toInt())
                    }

                    lessonBinding.root.setOnClickListener {
                        (activity as? MainActivity)?.replaceFragment(
                            VideoPlayerFragment.newInstance(courseId, lesson.id),
                            true
                        )
                    }

                    binding.syllabusContainer.addView(lessonBinding.root)
                }
            }

            // Inflate Quiz Row
            m.quiz?.let { quiz ->
                val quizBinding = ItemQuizRowBinding.inflate(inflater, binding.syllabusContainer, false)
                quizBinding.quizTitle.text = quiz.title

                val hasScore = currentProgress?.quizScores?.containsKey(m.id) == true

                if (hasScore) {
                    val score = currentProgress?.quizScores?.get(m.id) ?: 0
                    quizBinding.quizScoreBadge.text = "$score%"
                    quizBinding.quizScoreBadge.visibility = View.VISIBLE
                    quizBinding.quizSubtitle.text = "Retake to improve score"
                } else {
                    quizBinding.quizScoreBadge.visibility = View.GONE
                    quizBinding.quizSubtitle.text = "Test your knowledge"
                }

                quizBinding.root.setOnClickListener {
                    (activity as? MainActivity)?.replaceFragment(
                        QuizFragment.newInstance(courseId, m.id),
                        true
                    )
                }

                binding.syllabusContainer.addView(quizBinding.root)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_COURSE_ID = "course_id"

        @JvmStatic
        fun newInstance(courseId: String): CourseDetailFragment {
            val fragment = CourseDetailFragment()
            val args = Bundle()
            args.putString(ARG_COURSE_ID, courseId)
            fragment.arguments = args
            return fragment
        }
    }
}
