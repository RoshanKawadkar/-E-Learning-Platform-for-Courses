package com.example.elearningapp.data.remote

import com.example.elearningapp.model.Course
import com.example.elearningapp.model.Lesson
import com.example.elearningapp.model.Module
import com.example.elearningapp.model.Question
import com.example.elearningapp.model.Quiz

object MockData {
    private val courses = ArrayList<Course>()

    init {
        // --- COURSE 1 ---
        val kQ1 = Question(
            "k_q1",
            "Which keyword is used to declare a read-only variable in Kotlin?",
            listOf("var", "val", "const", "let"),
            1
        )
        val kQ2 = Question(
            "k_q2",
            "What is the default visibility modifier of classes in Kotlin?",
            listOf("public", "private", "protected", "internal"),
            0
        )
        val kQ3 = Question(
            "k_q3",
            "How do you declare a data class in Kotlin?",
            listOf("class Data", "data class", "struct", "class data"),
            1
        )

        val kotlinQuiz = Quiz("kotlin_quiz_1", "kotlin_essentials", "Kotlin Basics Quiz", listOf(kQ1, kQ2, kQ3))

        val kLesson1 = Lesson(
            "kotlin_intro",
            "kotlin_essentials",
            "1. Variables, Types, and Functions",
            "Understand how to declare variables, use basic types, and write reusable functions in Kotlin.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            "10:15"
        )

        val kLesson2 = Lesson(
            "kotlin_oop",
            "kotlin_essentials",
            "2. Object-Oriented Kotlin",
            "Learn how to write classes, handle inheritance, declare interfaces, and leverage data classes.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            "14:40"
        )

        val kModule1 = Module(
            "kotlin_essentials",
            "kotlin_compose_basics",
            "Module 1: Kotlin Essentials",
            listOf(kLesson1, kLesson2),
            kotlinQuiz
        )

        val cQ1 = Question(
            "c_q1",
            "Which function is used to retain state across recompositions?",
            listOf("remember", "saveState", "mutableStateOf", "state"),
            0
        )
        val cQ2 = Question(
            "c_q2",
            "What is the purpose of a Modifier in Compose?",
            listOf("Modifies the Java compiler", "Decorates or configures composables", "Changes the background color only", "Optimizes application execution speed"),
            1
        )

        val composeQuiz = Quiz("compose_quiz_1", "compose_ui", "Compose Layouts & State Quiz", listOf(cQ1, cQ2))

        val cLesson1 = Lesson(
            "compose_intro",
            "compose_ui",
            "3. First Composable Functions",
            "Build your very first UI component using Composable annotations and modifiers.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            "08:12"
        )

        val cLesson2 = Lesson(
            "compose_state",
            "compose_ui",
            "4. State & Recomposition",
            "Deep dive into remember, mutableStateOf, state hoisting, and how recomposition cycles trigger.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            "18:25"
        )

        val kModule2 = Module(
            "compose_ui",
            "kotlin_compose_basics",
            "Module 2: Jetpack Compose Fundamentals",
            listOf(cLesson1, cLesson2),
            composeQuiz
        )

        val course1 = Course(
            "kotlin_compose_basics",
            "Modern Android: Kotlin & Jetpack Compose",
            "Build beautiful, native Android applications using Jetpack Compose and Kotlin. In this course, you will learn layout nesting, state management, custom drawings, animations, and clean architecture.",
            "Sarah Jenkins, Google Developer Expert",
            "6.5 Hours",
            "Development",
            "https://images.unsplash.com/photo-1607799279861-4dd421887fb3?q=80&w=600&auto=format&fit=crop",
            listOf(kModule1, kModule2)
        )

        // --- COURSE 2 ---
        val aQ1 = Question(
            "a_q1",
            "Which layer of Clean Architecture contains business logic/rules?",
            listOf("Data Layer", "Presentation/UI Layer", "Domain Layer", "Framework Layer"),
            2
        )
        val aQ2 = Question(
            "a_q2",
            "Can the Domain Layer reference classes from the Data Layer?",
            listOf("Yes, always", "No, it violates the dependency rule", "Only interface models", "Only inside tests"),
            1
        )

        val archQuiz = Quiz("arch_quiz_1", "arch_intro", "Architecture Core Concepts Quiz", listOf(aQ1, aQ2))

        val aLesson1 = Lesson(
            "arch_principles",
            "arch_intro",
            "1. Introduction to Clean Architecture",
            "Learn why modularized layered architectures are preferred for enterprise projects.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            "12:15"
        )

        val aLesson2 = Lesson(
            "arch_repository",
            "arch_intro",
            "2. The Repository Pattern",
            "Implement single-sources of truth using Repository interfaces mapping local database caches and remote servers.",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            "22:05"
        )

        val aModule1 = Module(
            "arch_intro",
            "android_clean_architecture",
            "Module 1: Architecture Layers",
            listOf(aLesson1, aLesson2),
            archQuiz
        )

        val course2 = Course(
            "android_clean_architecture",
            "Advanced Android: MVVM & Clean Architecture",
            "Master professional Android development. Learn how to structure code into UI, Domain, and Data layers, write clean Unit Tests, use Coroutines/Flow, and manage dependencies.",
            "David Miller, Tech Lead at Android Devs",
            "12 Hours",
            "Architecture",
            "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?q=80&w=600&auto=format&fit=crop",
            listOf(aModule1)
        )

        // --- COURSE 3 ---
        val course3 = Course(
            "kotlin_coroutines_flow",
            "Asynchronous Coding with Kotlin Coroutines & Flow",
            "Master async programming. Understand Dispatchers, Jobs, Scopes, channels, cold/hot flows, and state sharing.",
            "Sarah Jenkins, Google Developer Expert",
            "4 Hours",
            "Development",
            "https://images.unsplash.com/photo-1618401471353-b98aedd07871?q=80&w=600&auto=format&fit=crop",
            ArrayList()
        )

        courses.add(course1)
        courses.add(course2)
        courses.add(course3)
    }

    @JvmStatic
    fun getCourses(): List<Course> {
        return courses
    }
}
