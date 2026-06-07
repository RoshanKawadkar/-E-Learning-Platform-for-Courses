package com.example.elearningapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey
    var courseId: String = "",
    var bookmarkedAt: Long = 0
)
