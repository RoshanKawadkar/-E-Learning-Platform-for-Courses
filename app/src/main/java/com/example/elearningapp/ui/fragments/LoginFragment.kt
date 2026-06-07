package com.example.elearningapp.ui.fragments

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.databinding.FragmentLoginBinding
import com.example.elearningapp.ui.viewmodel.AuthViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory
import com.example.elearningapp.data.repository.AuthRepository

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    private var isLoginMode = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory.getInstance(requireContext())
        authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.switchModeText.setOnClickListener {
            isLoginMode = !isLoginMode
            updateUI()
        }

        binding.submitButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (TextUtils.isEmpty(email) || !email.contains("@")) {
                showError("Please enter a valid email address.")
                return@setOnClickListener
            }

            if (TextUtils.isEmpty(password) || password.length < 6) {
                showError("Password must be at least 6 characters long.")
                return@setOnClickListener
            }

            setLoading(true)

            val callback = object : AuthRepository.AuthCallback {
                override fun onSuccess() {
                    if (isAdded) {
                        setLoading(false)
                        // The MainActivity observes authentication state and navigates automatically
                    }
                }

                override fun onFailure(e: Exception) {
                    if (isAdded) {
                        setLoading(false)
                        showError(e.message ?: "Authentication failed.")
                    }
                }
            }

            if (isLoginMode) {
                authViewModel.login(email, password, callback)
            } else {
                authViewModel.register(email, password, callback)
            }
        }
    }

    private fun updateUI() {
        if (isLoginMode) {
            binding.appSubtitle.text = "Access your learning portal"
            binding.submitButton.text = "Sign In"
            binding.switchModeText.text = "New to EduSphere? Create Account"
        } else {
            binding.appSubtitle.text = "Create an account to start learning"
            binding.submitButton.text = "Sign Up"
            binding.switchModeText.text = "Already have an account? Sign In"
        }
        binding.errorText.visibility = View.GONE
    }

    private fun setLoading(isLoading: Boolean) {
        binding.loginProgress.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.submitButton.isEnabled = !isLoading
        binding.emailInput.isEnabled = !isLoading
        binding.passwordInput.isEnabled = !isLoading
        binding.switchModeText.isEnabled = !isLoading
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
