package com.example.elearningapp.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE courseId = :courseId")
    fun getProgressForCourse(courseId: String): LiveData<ProgressEntity>

    @Query("SELECT * FROM user_progress WHERE courseId = :courseId")
    fun getProgressForCourseSync(courseId: String): ProgressEntity?

    @Query("SELECT * FROM user_progress")
    fun getAllProgress(): LiveData<List<ProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertProgress(progress: ProgressEntity)

    @Query("DELETE FROM user_progress")
    fun clearProgress()
}
