package com.example.elearningapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.elearningapp.databinding.FragmentVideoPlayerBinding
import com.example.elearningapp.data.video.VideoCacheManager
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.Lesson
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

@OptIn(UnstableApi::class)
class VideoPlayerFragment : Fragment() {

    private var _binding: FragmentVideoPlayerBinding? = null
    private val binding get() = _binding!!

    private lateinit var courseViewModel: CourseViewModel
    private lateinit var courseId: String
    private lateinit var lessonId: String

    private var player: ExoPlayer? = null
    private var currentSpeed = 1.0f
    private var currentLesson: Lesson? = null
    private var currentCourse: Course? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            courseId = it.getString(ARG_COURSE_ID) ?: ""
            lessonId = it.getString(ARG_LESSON_ID) ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { requireActivity().onBackPressed() }

        val factory = ViewModelFactory.getInstance(requireContext())
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        courseViewModel.getCourse(courseId).observe(viewLifecycleOwner) { course ->
            if (course != null) {
                currentCourse = course
                findAndBindLesson()
            }
        }

        binding.btnSpeed.setOnClickListener { togglePlaybackSpeed() }

        binding.btnComplete.setOnClickListener {
            courseViewModel.markLessonCompleted(courseId, lessonId)
            Toast.makeText(requireContext(), "Lesson marked as completed!", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
        }
    }

    private fun findAndBindLesson() {
        val course = currentCourse ?: return

        for (m in course.modules) {
            for (l in m.lessons) {
                if (l.id == lessonId) {
                    currentLesson = l
                    break
                }
            }
        }

        val lesson = currentLesson
        if (lesson != null) {
            binding.lessonTitle.text = lesson.title
            binding.lessonInstructor.text = course.instructor
            binding.lessonDescription.text = lesson.description
            initializePlayer()
        } else {
            Toast.makeText(requireContext(), "Lesson not found.", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
        }
    }

    private fun initializePlayer() {
        if (player != null || currentLesson == null) return

        player = ExoPlayer.Builder(requireContext()).build().also { exoPlayer ->
            binding.playerView.player = exoPlayer

            val mediaItem = MediaItem.fromUri(currentLesson!!.videoUrl)
            val mediaSource = DefaultMediaSourceFactory(VideoCacheManager.getCacheDataSourceFactory(requireContext()))
                .createMediaSource(mediaItem)

            exoPlayer.setMediaSource(mediaSource)
            exoPlayer.prepare()
            exoPlayer.playbackParameters = PlaybackParameters(currentSpeed)
            exoPlayer.playWhenReady = true
        }
    }

    private fun togglePlaybackSpeed() {
        currentSpeed = when (currentSpeed) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }

        binding.btnSpeed.text = "${currentSpeed}x"
        player?.playbackParameters = PlaybackParameters(currentSpeed)
    }

    private fun releasePlayer() {
        player?.let {
            it.release()
            player = null
        }
    }

    override fun onStart() {
        super.onStart()
        if (player == null && currentLesson != null) {
            initializePlayer()
        }
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        releasePlayer()
        _binding = null
    }

    companion object {
        private const val ARG_COURSE_ID = "course_id"
        private const val ARG_LESSON_ID = "lesson_id"

        @JvmStatic
        fun newInstance(courseId: String, lessonId: String): VideoPlayerFragment {
            val fragment = VideoPlayerFragment()
            val args = Bundle()
            args.putString(ARG_COURSE_ID, courseId)
            args.putString(ARG_LESSON_ID, lessonId)
            fragment.arguments = args
            return fragment
        }
    }
}
