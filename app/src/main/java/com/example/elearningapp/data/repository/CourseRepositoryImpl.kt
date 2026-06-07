package com.example.elearningapp.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.map
import com.example.elearningapp.data.local.*
import com.example.elearningapp.data.remote.FirebaseService
import com.example.elearningapp.data.remote.MockData
import com.example.elearningapp.model.Course
import com.example.elearningapp.model.Module
import com.example.elearningapp.model.UserProgress
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.concurrent.Executors

class CourseRepositoryImpl(
    private val courseDao: CourseDao,
    private val progressDao: ProgressDao,
    private val bookmarkDao: BookmarkDao
) : CourseRepository {

    private val executor = Executors.newSingleThreadExecutor()
    private val gson = Gson()

    init {
        // Preload mock data if DB is empty
        executor.execute {
            try {
                val mockCourses = MockData.getCourses()
                val entities = ArrayList<CourseEntity>()
                for (c in mockCourses) {
                    entities.add(
                        CourseEntity(
                            c.id,
                            c.title,
                            c.description,
                            c.instructor,
                            c.duration,
                            c.category,
                            c.thumbnailUrl,
                            gson.toJson(c.modules)
                        )
                    )
                }
                courseDao.insertCourses(entities)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getCourses(): LiveData<List<Course>> {
        return courseDao.getAllCourses().map { entities ->
            val list = ArrayList<Course>()
            if (entities != null) {
                for (e in entities) {
                    toDomain(e)?.let { list.add(it) }
                }
            }
            list
        }
    }

    override fun getBookmarkedCourses(): LiveData<List<Course>> {
        val result = MediatorLiveData<List<Course>>()
        val coursesLive = getCourses()
        val bookmarksLive = bookmarkDao.getAllBookmarks()

        result.addSource(coursesLive) { allCourses ->
            combineBookmarks(result, allCourses, bookmarksLive.value)
        }
        result.addSource(bookmarksLive) { bookmarks ->
            combineBookmarks(result, coursesLive.value, bookmarks)
        }

        return result
    }

    private fun combineBookmarks(
        result: MediatorLiveData<List<Course>>,
        allCourses: List<Course>?,
        bookmarks: List<BookmarkEntity>?
    ) {
        if (allCourses == null || bookmarks == null) {
            result.value = ArrayList()
            return
        }
        val bookmarkedIds = HashSet<String>()
        for (b in bookmarks) {
            bookmarkedIds.add(b.courseId)
        }
        val filtered = ArrayList<Course>()
        for (c in allCourses) {
            if (bookmarkedIds.contains(c.id)) {
                filtered.add(c)
            }
        }
        result.value = filtered
    }

    override fun getCourse(id: String): LiveData<Course?> {
        return courseDao.getCourseById(id).map { toDomain(it) }
    }

    override fun getProgress(courseId: String): LiveData<UserProgress?> {
        return progressDao.getProgressForCourse(courseId).map { toDomain(it) }
    }

    override fun getAllProgress(): LiveData<List<UserProgress>> {
        return progressDao.getAllProgress().map { entities ->
            val list = ArrayList<UserProgress>()
            if (entities != null) {
                for (e in entities) {
                    toDomain(e)?.let { list.add(it) }
                }
            }
            list
        }
    }

    override fun isBookmarked(courseId: String): LiveData<Boolean> {
        return bookmarkDao.isBookmarked(courseId)
    }

    override fun markLessonCompleted(courseId: String, lessonId: String) {
        executor.execute {
            val current = progressDao.getProgressForCourseSync(courseId)
            val completed = HashSet<String>()
            val scores = HashMap<String, Int>()

            if (current != null) {
                val setType = object : TypeToken<HashSet<String>>() {}.type
                val decodedSet: Set<String>? = gson.fromJson(current.completedLessonIdsJson, setType)
                if (decodedSet != null) completed.addAll(decodedSet)

                val mapType = object : TypeToken<HashMap<String, Int>>() {}.type
                val decodedMap: Map<String, Int>? = gson.fromJson(current.quizScoresJson, mapType)
                if (decodedMap != null) scores.putAll(decodedMap)
            }

            completed.add(lessonId)

            val updated = ProgressEntity(
                courseId,
                gson.toJson(completed),
                gson.toJson(scores),
                System.currentTimeMillis()
            )
            progressDao.insertProgress(updated)

            // Sync to Firebase if online
            val email = if (FirebaseService.getAuth() != null && FirebaseService.getAuth()?.currentUser != null) {
                FirebaseService.getAuth()?.currentUser?.email
            } else null
            val db = FirebaseService.getFirestore()
            if (email != null && db != null) {
                val data = HashMap<String, Any>()
                data["courseId"] = courseId
                data["completedLessonIds"] = ArrayList(completed)
                data["quizScores"] = scores
                data["lastUpdated"] = System.currentTimeMillis()

                db.collection("users").document(email)
                    .collection("progress").document(courseId).set(data)
            }
        }
    }

    override fun saveQuizScore(courseId: String, moduleId: String, score: Int) {
        executor.execute {
            val current = progressDao.getProgressForCourseSync(courseId)
            val completed = HashSet<String>()
            val scores = HashMap<String, Int>()

            if (current != null) {
                val setType = object : TypeToken<HashSet<String>>() {}.type
                val decodedSet: Set<String>? = gson.fromJson(current.completedLessonIdsJson, setType)
                if (decodedSet != null) completed.addAll(decodedSet)

                val mapType = object : TypeToken<HashMap<String, Int>>() {}.type
                val decodedMap: Map<String, Int>? = gson.fromJson(current.quizScoresJson, mapType)
                if (decodedMap != null) scores.putAll(decodedMap)
            }

            scores[moduleId] = score

            val updated = ProgressEntity(
                courseId,
                gson.toJson(completed),
                gson.toJson(scores),
                System.currentTimeMillis()
            )
            progressDao.insertProgress(updated)

            // Sync to Firebase if online
            val email = if (FirebaseService.getAuth() != null && FirebaseService.getAuth()?.currentUser != null) {
                FirebaseService.getAuth()?.currentUser?.email
            } else null
            val db = FirebaseService.getFirestore()
            if (email != null && db != null) {
                val data = HashMap<String, Any>()
                data["courseId"] = courseId
                data["completedLessonIds"] = ArrayList(completed)
                data["quizScores"] = scores
                data["lastUpdated"] = System.currentTimeMillis()

                db.collection("users").document(email)
                    .collection("progress").document(courseId).set(data)
            }
        }
    }

    override fun toggleBookmark(courseId: String) {
        executor.execute {
            val isBookmarked = bookmarkDao.isBookmarkedSync(courseId)
            val email = if (FirebaseService.getAuth() != null && FirebaseService.getAuth()?.currentUser != null) {
                FirebaseService.getAuth()?.currentUser?.email
            } else null
            val db = FirebaseService.getFirestore()

            if (isBookmarked) {
                bookmarkDao.deleteBookmark(courseId)
                if (email != null && db != null) {
                    db.collection("users").document(email)
                        .collection("bookmarks").document(courseId).delete()
                }
            } else {
                bookmarkDao.insertBookmark(BookmarkEntity(courseId, System.currentTimeMillis()))
                if (email != null && db != null) {
                    val data = HashMap<String, Any>()
                    data["courseId"] = courseId
                    data["bookmarkedAt"] = System.currentTimeMillis()
                    db.collection("users").document(email)
                        .collection("bookmarks").document(courseId).set(data)
                }
            }
        }
    }

    override fun syncWithFirebase(email: String) {
        val db = FirebaseService.getFirestore() ?: return

        // Fetch Remote Progress
        db.collection("users").document(email).collection("progress").get()
            .addOnSuccessListener { querySnapshot ->
                executor.execute {
                    for (doc in querySnapshot.documents) {
                        val courseId = doc.id
                        val completed = doc.get("completedLessonIds") as? List<String>
                        val rawScores = doc.get("quizScores") as? Map<String, Long>
                        val remoteLastUpdated = doc.getLong("lastUpdated")

                        val scores = HashMap<String, Int>()
                        if (rawScores != null) {
                            for ((key, value) in rawScores) {
                                scores[key] = value.toInt()
                            }
                        }

                        val local = progressDao.getProgressForCourseSync(courseId)
                        val localUpdated = local?.lastUpdated ?: 0
                        val remoteUpdated = remoteLastUpdated ?: 0

                        if (local == null || localUpdated < remoteUpdated) {
                            val completedSet = HashSet(completed ?: ArrayList())
                            progressDao.insertProgress(
                                ProgressEntity(
                                    courseId,
                                    gson.toJson(completedSet),
                                    gson.toJson(scores),
                                    remoteUpdated
                                )
                            )
                        }
                    }
                }
            }

        // Fetch Remote Bookmarks
        db.collection("users").document(email).collection("bookmarks").get()
            .addOnSuccessListener { querySnapshot ->
                executor.execute {
                    for (doc in querySnapshot.documents) {
                        val courseId = doc.id
                        val bookmarkedAt = doc.getLong("bookmarkedAt")
                        val time = bookmarkedAt ?: System.currentTimeMillis()
                        bookmarkDao.insertBookmark(BookmarkEntity(courseId, time))
                    }
                }
            }
    }

    private fun toDomain(entity: CourseEntity?): Course? {
        if (entity == null) return null
        val listType = object : TypeToken<List<Module>>() {}.type
        val modules: List<Module>? = gson.fromJson(entity.modulesJson, listType)
        return Course(
            entity.id,
            entity.title,
            entity.description,
            entity.instructor,
            entity.duration,
            entity.category,
            entity.thumbnailUrl,
            modules ?: ArrayList()
        )
    }

    private fun toDomain(entity: ProgressEntity?): UserProgress? {
        if (entity == null) return null
        val setType = object : TypeToken<HashSet<String>>() {}.type
        val completed: Set<String>? = gson.fromJson(entity.completedLessonIdsJson, setType)

        val mapType = object : TypeToken<HashMap<String, Int>>() {}.type
        val scores: Map<String, Int>? = gson.fromJson(entity.quizScoresJson, mapType)

        return UserProgress(
            entity.courseId,
            completed ?: HashSet(),
            scores ?: HashMap()
        )
    }
}
