package com.example.elearningapp.model

data class UserProgress(
    var courseId: String = "",
    var completedLessonIds: Set<String> = HashSet(),
    var quizScores: Map<String, Int> = HashMap()
)
