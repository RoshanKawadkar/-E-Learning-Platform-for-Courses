package com.example.elearningapp.data.repository

import androidx.lifecycle.LiveData
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.UserProgress

interface CourseRepository {
    fun getCourses(): LiveData<List<Course>>
    fun getBookmarkedCourses(): LiveData<List<Course>>
    fun getCourse(id: String): LiveData<Course?>
    fun getProgress(courseId: String): LiveData<UserProgress?>
    fun getAllProgress(): LiveData<List<UserProgress>>
    fun isBookmarked(courseId: String): LiveData<Boolean>
    
    fun markLessonCompleted(courseId: String, lessonId: String)
    fun saveQuizScore(courseId: String, moduleId: String, score: Int)
    fun toggleBookmark(courseId: String)
    fun syncWithFirebase(email: String)
}
