package com.example.elearningapp.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.card.MaterialCardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.databinding.FragmentQuizBinding
import com.example.elearningapp.databinding.ItemQuizOptionBinding
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.Question
import com.example.elearningapp.model.Quiz
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var courseViewModel: CourseViewModel
    private lateinit var courseId: String
    private lateinit var moduleId: String

    private var currentQuiz: Quiz? = null
    private var questions: List<Question> = ArrayList()
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private var selectedOptionIndex = -1
    private var isAnswerSubmitted = false

    private val optionCards = ArrayList<MaterialCardView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            courseId = it.getString(ARG_COURSE_ID) ?: ""
            moduleId = it.getString(ARG_MODULE_ID) ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.quizToolbar.setNavigationOnClickListener { requireActivity().onBackPressed() }

        val factory = ViewModelFactory.getInstance(requireContext())
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        courseViewModel.getCourse(courseId).observe(viewLifecycleOwner) { course ->
            if (course != null) {
                findAndLoadQuiz(course)
            }
        }

        binding.btnAction.setOnClickListener { handleActionClick() }
        binding.btnFinish.setOnClickListener { requireActivity().onBackPressed() }
    }

    private fun findAndLoadQuiz(course: Course) {
        for (m in course.modules) {
            if (m.id == moduleId && m.quiz != null) {
                currentQuiz = m.quiz
                break
            }
        }

        val quiz = currentQuiz
        if (quiz != null) {
            questions = quiz.questions
            displayQuestion()
        } else {
            Toast.makeText(requireContext(), "Quiz data not found.", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
        }
    }

    private fun displayQuestion() {
        if (currentQuestionIndex >= questions.size) {
            showResults()
            return
        }

        binding.quizContent.visibility = View.VISIBLE
        binding.quizResult.visibility = View.GONE

        val question = questions[currentQuestionIndex]
        binding.quizProgress.max = questions.size
        binding.quizProgress.progress = currentQuestionIndex + 1
        binding.questionCount.text = "Question ${currentQuestionIndex + 1} of ${questions.size}"
        binding.questionText.text = question.text

        binding.optionsContainer.removeAllViews()
        optionCards.clear()
        val inflater = LayoutInflater.from(requireContext())

        val options = question.options
        for (i in options.indices) {
            val optionBinding = ItemQuizOptionBinding.inflate(inflater, binding.optionsContainer, false)
            optionBinding.optionText.text = options[i]

            val index = i
            val card = optionBinding.root as MaterialCardView
            optionCards.add(card)

            card.setOnClickListener {
                if (!isAnswerSubmitted) {
                    selectedOptionIndex = index
                    highlightSelectedOption()
                    binding.btnAction.isEnabled = true
                }
            }

            binding.optionsContainer.addView(card)
        }

        selectedOptionIndex = -1
        isAnswerSubmitted = false
        binding.btnAction.isEnabled = false
        binding.btnAction.text = "Submit Answer"
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(0xFF38BDF8.toInt())
    }

    private fun highlightSelectedOption() {
        for (i in optionCards.indices) {
            val card = optionCards[i]
            if (i == selectedOptionIndex) {
                card.setCardBackgroundColor(0xFF26335E.toInt())
                // Draw dynamic boundary
                card.strokeColor = 0xFF6366F1.toInt()
                card.strokeWidth = 4
            } else {
                card.setCardBackgroundColor(0xFF151C33.toInt())
                card.strokeWidth = 0
            }
        }
    }

    private fun handleActionClick() {
        if (!isAnswerSubmitted) {
            submitAnswer()
        } else {
            currentQuestionIndex++
            displayQuestion()
        }
    }

    private fun submitAnswer() {
        isAnswerSubmitted = true
        val question = questions[currentQuestionIndex]
        val correctIndex = question.correctOptionIndex

        // Check answer correctness
        val isCorrect = (selectedOptionIndex == correctIndex)
        if (isCorrect) {
            correctAnswersCount++
        }

        // Highlight options: selected wrong is Red, correct is Green
        for (i in optionCards.indices) {
            val card = optionCards[i]
            card.strokeWidth = 0 // Clear highlight strokes

            if (i == correctIndex) {
                // Correct answer turns Green
                card.setCardBackgroundColor(0xFF10B981.toInt())
                val txt = card.findViewById<TextView>(com.example.elearningapp.R.id.option_text)
                txt.setTextColor(0xFFFFFFFF.toInt())
            } else if (i == selectedOptionIndex) {
                // Wrong selected answer turns Red
                card.setCardBackgroundColor(0xFFEF4444.toInt())
                val txt = card.findViewById<TextView>(com.example.elearningapp.R.id.option_text)
                txt.setTextColor(0xFFFFFFFF.toInt())
            } else {
                // Inactive answers dim slightly
                card.setCardBackgroundColor(0xFF151C33.toInt())
                card.alpha = 0.6f
            }
        }

        // Action button text updates
        if (currentQuestionIndex == questions.size - 1) {
            binding.btnAction.text = "View Results"
        } else {
            binding.btnAction.text = "Next Question"
        }
        binding.btnAction.backgroundTintList = ColorStateList.valueOf(0xFF6366F1.toInt())
    }

    private fun showResults() {
        binding.quizContent.visibility = View.GONE
        binding.quizResult.visibility = View.VISIBLE

        val percent = (correctAnswersCount * 100) / questions.size
        binding.resultScore.text = "You scored $correctAnswersCount out of ${questions.size}"
        binding.resultPercent.text = "$percent%"

        if (percent >= 80) {
            binding.resultPercent.setTextColor(0xFF10B981.toInt()) // Emerald Green
        } else if (percent >= 50) {
            binding.resultPercent.setTextColor(0xFFF59E0B.toInt()) // Amber Orange
        } else {
            binding.resultPercent.setTextColor(0xFFEF4444.toInt()) // Red
        }

        // Save progress score
        courseViewModel.saveQuizScore(courseId, moduleId, percent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_COURSE_ID = "course_id"
        private const val ARG_MODULE_ID = "module_id"

        @JvmStatic
        fun newInstance(courseId: String, moduleId: String): QuizFragment {
            val fragment = QuizFragment()
            val args = Bundle()
            args.putString(ARG_COURSE_ID, courseId)
            args.putString(ARG_MODULE_ID, moduleId)
            fragment.arguments = args
            return fragment
        }
    }
}
