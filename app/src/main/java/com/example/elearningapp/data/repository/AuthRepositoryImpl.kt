package com.example.elearningapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.elearningapp.data.remote.FirebaseService

class AuthRepositoryImpl(context: Context) : AuthRepository {
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("mock_auth_prefs", Context.MODE_PRIVATE)
    private val currentUserEmail = MutableLiveData<String?>(null)

    init {
        val firebaseAuth = FirebaseService.getAuth()
        if (firebaseAuth != null) {
            val user = firebaseAuth.currentUser
            currentUserEmail.value = user?.email
            firebaseAuth.addAuthStateListener { auth ->
                val u = auth.currentUser
                currentUserEmail.value = u?.email
            }
        } else {
            // Read mock session
            currentUserEmail.value = sharedPrefs.getString("logged_in_user", null)
        }
    }

    override fun getCurrentUserEmail(): LiveData<String?> {
        return currentUserEmail
    }

    override fun login(email: String, password: String, callback: AuthRepository.AuthCallback) {
        val firebaseAuth = FirebaseService.getAuth()
        if (firebaseAuth != null) {
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser
                        currentUserEmail.value = user?.email
                        callback.onSuccess()
                    } else {
                        callback.onFailure(task.exception ?: Exception("Unknown authentication error"))
                    }
                }
        } else {
            // Mock login validation
            if (email.contains("@") && password.length >= 6) {
                sharedPrefs.edit().putString("logged_in_user", email).apply()
                currentUserEmail.value = email
                callback.onSuccess()
            } else {
                callback.onFailure(IllegalArgumentException("Invalid email format or password must be >= 6 characters"))
            }
        }
    }

    override fun register(email: String, password: String, callback: AuthRepository.AuthCallback) {
        val firebaseAuth = FirebaseService.getAuth()
        if (firebaseAuth != null) {
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser
                        currentUserEmail.value = user?.email
                        callback.onSuccess()
                    } else {
                        callback.onFailure(task.exception ?: Exception("Unknown registration error"))
                    }
                }
        } else {
            // Mock register validation
            if (email.contains("@") && password.length >= 6) {
                sharedPrefs.edit().putString("logged_in_user", email).apply()
                currentUserEmail.value = email
                callback.onSuccess()
            } else {
                callback.onFailure(IllegalArgumentException("Invalid email format or password must be >= 6 characters"))
            }
        }
    }

    override fun logout(callback: AuthRepository.AuthCallback) {
        val firebaseAuth = FirebaseService.getAuth()
        if (firebaseAuth != null) {
            try {
                firebaseAuth.signOut()
                currentUserEmail.value = null
                callback.onSuccess()
            } catch (e: Exception) {
                callback.onFailure(e)
            }
        } else {
            sharedPrefs.edit().remove("logged_in_user").apply()
            currentUserEmail.value = null
            callback.onSuccess()
        }
    }
}
