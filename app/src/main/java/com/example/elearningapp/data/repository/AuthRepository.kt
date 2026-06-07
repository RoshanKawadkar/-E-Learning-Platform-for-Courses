package com.example.elearningapp.data.repository

import androidx.lifecycle.LiveData

interface AuthRepository {
    fun getCurrentUserEmail(): LiveData<String?>
    fun login(email: String, password: String, callback: AuthCallback)
    fun register(email: String, password: String, callback: AuthCallback)
    fun logout(callback: AuthCallback)

    interface AuthCallback {
        fun onSuccess()
        fun onFailure(e: Exception)
    }
}
