package com.example.elearningapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.elearningapp.data.repository.AuthRepository

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    fun getCurrentUserEmail(): LiveData<String?> {
        return authRepository.getCurrentUserEmail()
    }

    fun login(email: String, password: String, callback: AuthRepository.AuthCallback) {
        authRepository.login(email, password, callback)
    }

    fun register(email: String, password: String, callback: AuthRepository.AuthCallback) {
        authRepository.register(email, password, callback)
    }

    fun logout(callback: AuthRepository.AuthCallback) {
        authRepository.logout(callback)
    }
}
