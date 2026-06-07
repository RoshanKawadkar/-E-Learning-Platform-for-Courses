package com.example.elearningapp.model

data class Question(
    var id: String = "",
    var text: String = "",
    var options: List<String> = ArrayList(),
    var correctOptionIndex: Int = 0
)
