package com.example.elearningapp.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAt DESC")
    fun getAllBookmarks(): LiveData<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE courseId = :courseId")
    fun deleteBookmark(courseId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE courseId = :courseId)")
    fun isBookmarked(courseId: String): LiveData<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE courseId = :courseId)")
    fun isBookmarkedSync(courseId: String): Boolean
}
