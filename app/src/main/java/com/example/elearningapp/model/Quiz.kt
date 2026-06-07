package com.example.elearningapp.model

data class Quiz(
    var id: String = "",
    var moduleId: String = "",
    var title: String = "",
    var questions: List<Question> = ArrayList()
)
