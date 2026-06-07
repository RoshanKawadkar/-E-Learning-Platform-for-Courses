package com.example.elearningapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.databinding.FragmentProfileBinding
import com.example.elearningapp.data.video.VideoCacheManager
import com.example.elearningapp.ui.viewmodel.AuthViewModel
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory
import com.example.elearningapp.data.repository.AuthRepository
import java.io.File
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    private lateinit var courseViewModel: CourseViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory.getInstance(requireContext())
        authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        // Bind user details
        authViewModel.getCurrentUserEmail().observe(viewLifecycleOwner) { email ->
            if (email != null) {
                binding.profileEmail.text = email
                val firstChar = email.substring(0, 1).uppercase(Locale.getDefault())
                binding.avatarText.text = firstChar
            }
        }

        // Calculate and bind stats
        courseViewModel.getAllProgress().observe(viewLifecycleOwner) { progressList ->
            var completedLessons = 0
            var takenQuizzes = 0
            if (progressList != null) {
                for (progress in progressList) {
                    completedLessons += progress.completedLessonIds.size
                    takenQuizzes += progress.quizScores.size
                }
            }
            binding.statLessons.text = completedLessons.toString()
            binding.statQuizzes.text = takenQuizzes.toString()
        }

        updateCacheSize()

        binding.btnClearCache.setOnClickListener {
            VideoCacheManager.clearCache()
            updateCacheSize()
            Toast.makeText(requireContext(), "Offline media cache cleared", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            authViewModel.logout(object : AuthRepository.AuthCallback {
                override fun onSuccess() {
                    if (isAdded) {
                        Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(e: Exception) {
                    if (isAdded) {
                        Toast.makeText(requireContext(), "Logout failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }
    }

    private fun updateCacheSize() {
        if (!isAdded) return
        val cacheDir = File(requireContext().cacheDir, "exoplayer_video_cache")
        val size = getDirSize(cacheDir)
        val sizeMb = size.toDouble() / (1024 * 1024)
        binding.statCache.text = String.format(Locale.getDefault(), "%.1f MB", sizeMb)
    }

    private fun getDirSize(dir: File?): Long {
        var size: Long = 0
        if (dir != null && dir.isDirectory) {
            val files = dir.listFiles()
            if (files != null) {
                for (f in files) {
                    size += if (f.isDirectory) {
                        getDirSize(f)
                    } else {
                        f.length()
                    }
                }
            }
        } else if (dir != null && dir.isFile) {
            size += dir.length()
        }
        return size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
