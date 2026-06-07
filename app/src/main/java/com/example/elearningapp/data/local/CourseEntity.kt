package com.example.elearningapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var instructor: String = "",
    var duration: String = "",
    var category: String = "",
    var thumbnailUrl: String = "",
    var modulesJson: String = ""
)
