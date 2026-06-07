package com.example.elearningapp.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.elearningapp.MainActivity
import com.example.elearningapp.databinding.FragmentHomeBinding
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.Lesson
import com.example.elearningapp.model.UserProgress
import com.example.elearningapp.ui.adapters.CourseAdapter
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

class HomeFragment : Fragment(), CourseAdapter.OnCourseClickListener {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var courseViewModel: CourseViewModel
    private lateinit var courseAdapter: CourseAdapter

    private var allCourses: List<Course> = ArrayList()
    private var allProgress: List<UserProgress> = ArrayList()
    private var selectedCategory: String = "All"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // RecyclerView setup
        courseAdapter = CourseAdapter(this)
        binding.coursesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.coursesRecycler.adapter = courseAdapter

        val factory = ViewModelFactory.getInstance(requireContext())
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        // Fetch courses and progress
        courseViewModel.getCourses().observe(viewLifecycleOwner) { courses ->
            if (courses != null) {
                allCourses = courses
                filterAndDisplayCourses()
                updateContinueLearning()
            }
        }

        courseViewModel.getAllProgress().observe(viewLifecycleOwner) { progress ->
            if (progress != null) {
                allProgress = progress
                updateContinueLearning()
            }
        }

        // Set up category buttons
        binding.catAll.setOnClickListener { selectCategory("All") }
        binding.catDev.setOnClickListener { selectCategory("Development") }
        binding.catArch.setOnClickListener { selectCategory("Architecture") }

        // Set up search bar
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAndDisplayCourses()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Initial category state
        updateCategoryStyles()
    }

    private fun selectCategory(category: String) {
        selectedCategory = category
        updateCategoryStyles()
        filterAndDisplayCourses()
    }

    private fun updateCategoryStyles() {
        val activeBg = 0xFF6366F1.toInt()
        val activeText = 0xFFFFFFFF.toInt()
        val inactiveBg = 0xFF151C33.toInt()
        val inactiveText = 0xFF94A3B8.toInt()

        binding.catAll.backgroundTintList = ColorStateList.valueOf(
            if (selectedCategory == "All") activeBg else inactiveBg
        )
        binding.catAll.setTextColor(if (selectedCategory == "All") activeText else inactiveText)

        binding.catDev.backgroundTintList = ColorStateList.valueOf(
            if (selectedCategory == "Development") activeBg else inactiveBg
        )
        binding.catDev.setTextColor(if (selectedCategory == "Development") activeText else inactiveText)

        binding.catArch.backgroundTintList = ColorStateList.valueOf(
            if (selectedCategory == "Architecture") activeBg else inactiveBg
        )
        binding.catArch.setTextColor(if (selectedCategory == "Architecture") activeText else inactiveText)
    }

    private fun filterAndDisplayCourses() {
        val query = binding.searchInput.text.toString().trim().lowercase()
        val filtered = ArrayList<Course>()

        for (c in allCourses) {
            val matchesCategory = selectedCategory == "All" || c.category.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = query.isEmpty() || 
                c.title.lowercase().contains(query) || 
                c.description.lowercase().contains(query)

            if (matchesCategory && matchesSearch) {
                filtered.add(c)
            }
        }
        courseAdapter.setCourses(filtered)
    }

    private fun updateContinueLearning() {
        if (allCourses.isEmpty() || allProgress.isEmpty()) {
            binding.continueCard.visibility = View.GONE
            return
        }

        var activeCourse: Course? = null
        var activePercent = 0
        var nextLessonTitle = ""

        for (p in allProgress) {
            if (p.completedLessonIds.isEmpty()) {
                continue
            }

            var course: Course? = null
            for (c in allCourses) {
                if (c.id == p.courseId) {
                    course = c
                    break
                }
            }

            if (course == null) continue

            var totalLessons = 0
            val lessonsList = ArrayList<Lesson>()
            for (m in course.modules) {
                totalLessons += m.lessons.size
                lessonsList.addAll(m.lessons)
            }

            if (totalLessons == 0) continue

            val completedCount = p.completedLessonIds.size
            if (completedCount > 0 && completedCount < totalLessons) {
                val percent = (completedCount * 100) / totalLessons
                var nextLesson: Lesson? = null
                for (l in lessonsList) {
                    if (!p.completedLessonIds.contains(l.id)) {
                        nextLesson = l
                        break
                    }
                }

                activeCourse = course
                activePercent = percent
                nextLessonTitle = if (nextLesson != null) {
                    "Next up: ${nextLesson.title}"
                } else {
                    "Next up: Quiz"
                }
                break
            }
        }

        if (activeCourse != null) {
            binding.continueCard.visibility = View.VISIBLE
            binding.continueTitle.text = activeCourse.title
            binding.continuePercent.text = "$activePercent% Done"
            binding.continueLesson.text = nextLessonTitle
            binding.continueProgress.progress = activePercent

            val fCourse = activeCourse
            binding.continueCard.setOnClickListener { onCourseClick(fCourse) }
        } else {
            binding.continueCard.visibility = View.GONE
        }
    }

    override fun onCourseClick(course: Course) {
        (activity as? MainActivity)?.replaceFragment(
            CourseDetailFragment.newInstance(course.id),
            true
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
