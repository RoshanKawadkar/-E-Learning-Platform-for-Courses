package com.example.elearningapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.elearningapp.data.repository.CourseRepository
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.UserProgress

class CourseViewModel(private val courseRepository: CourseRepository) : ViewModel() {

    fun getCourses(): LiveData<List<Course>> {
        return courseRepository.getCourses()
    }

    fun getBookmarkedCourses(): LiveData<List<Course>> {
        return courseRepository.getBookmarkedCourses()
    }

    fun getCourse(id: String): LiveData<Course?> {
        return courseRepository.getCourse(id)
    }

    fun getProgress(courseId: String): LiveData<UserProgress?> {
        return courseRepository.getProgress(courseId)
    }

    fun getAllProgress(): LiveData<List<UserProgress>> {
        return courseRepository.getAllProgress()
    }

    fun isBookmarked(courseId: String): LiveData<Boolean> {
        return courseRepository.isBookmarked(courseId)
    }

    fun markLessonCompleted(courseId: String, lessonId: String) {
        courseRepository.markLessonCompleted(courseId, lessonId)
    }

    fun saveQuizScore(courseId: String, moduleId: String, score: Int) {
        courseRepository.saveQuizScore(courseId, moduleId, score)
    }

    fun toggleBookmark(courseId: String) {
        courseRepository.toggleBookmark(courseId)
    }

    fun syncWithFirebase(email: String) {
        courseRepository.syncWithFirebase(email)
    }
}
