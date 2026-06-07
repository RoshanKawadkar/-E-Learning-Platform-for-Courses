package com.example.elearningapp.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.data.local.AppDatabase
import com.example.elearningapp.data.repository.AuthRepository
import com.example.elearningapp.data.repository.AuthRepositoryImpl
import com.example.elearningapp.data.repository.CourseRepository
import com.example.elearningapp.data.repository.CourseRepositoryImpl

class ViewModelFactory private constructor(context: Context) : ViewModelProvider.Factory {
    val authRepository: AuthRepository
    val courseRepository: CourseRepository

    init {
        val appContext = context.applicationContext
        authRepository = AuthRepositoryImpl(appContext)

        val db = AppDatabase.getInstance(appContext)
        courseRepository = CourseRepositoryImpl(
            db.courseDao(),
            db.progressDao(),
            db.bookmarkDao()
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(CourseViewModel::class.java) -> {
                CourseViewModel(courseRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        @JvmStatic
        fun getInstance(context: Context): ViewModelFactory {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ViewModelFactory(context).also { INSTANCE = it }
            }
        }
    }
}
