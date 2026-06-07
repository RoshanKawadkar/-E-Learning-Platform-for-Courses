package com.example.elearningapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.elearningapp.MainActivity
import com.example.elearningapp.databinding.FragmentBookmarksBinding
import com.example.elearningapp.model.Course
import com.example.elearningapp.ui.adapters.CourseAdapter
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

class BookmarksFragment : Fragment(), CourseAdapter.OnCourseClickListener {

    private var _binding: FragmentBookmarksBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var courseViewModel: CourseViewModel
    private lateinit var courseAdapter: CourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // RecyclerView setup
        courseAdapter = CourseAdapter(this)
        binding.bookmarksRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.bookmarksRecycler.adapter = courseAdapter

        val factory = ViewModelFactory.getInstance(requireContext())
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        // Observe bookmarked courses
        courseViewModel.getBookmarkedCourses().observe(viewLifecycleOwner) { courses ->
            if (!courses.isNullOrEmpty()) {
                courseAdapter.setCourses(courses)
                binding.bookmarksRecycler.visibility = View.VISIBLE
                binding.emptyState.visibility = View.GONE
            } else {
                binding.bookmarksRecycler.visibility = View.GONE
                binding.emptyState.visibility = View.VISIBLE
            }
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
