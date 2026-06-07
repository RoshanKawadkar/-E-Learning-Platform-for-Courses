package com.example.elearningapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class ProgressEntity(
    @PrimaryKey
    var courseId: String = "",
    var completedLessonIdsJson: String = "",
    var quizScoresJson: String = "",
    var lastUpdated: Long = 0
)
