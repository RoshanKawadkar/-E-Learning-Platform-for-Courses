package com.example.elearningapp.model

data class Course(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var instructor: String = "",
    var duration: String = "",
    var category: String = "",
    var thumbnailUrl: String = "",
    var modules: List<Module> = ArrayList()
)
