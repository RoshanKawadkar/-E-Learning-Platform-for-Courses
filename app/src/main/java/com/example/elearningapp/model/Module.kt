package com.example.elearningapp.model

data class Module(
    var id: String = "",
    var courseId: String = "",
    var title: String = "",
    var lessons: List<Lesson> = ArrayList(),
    var quiz: Quiz? = null
)
