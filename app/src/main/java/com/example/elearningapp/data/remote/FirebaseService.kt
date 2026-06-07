package com.example.elearningapp.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseService {
    private const val TAG = "FirebaseService"
    private var isFirebaseAvailable = false

    @JvmStatic
    fun initialize(context: Context) {
        try {
            val apps = FirebaseApp.getApps(context)
            if (apps.isNotEmpty()) {
                isFirebaseAvailable = true
                Log.d(TAG, "Firebase already initialized.")
            } else {
                FirebaseApp.initializeApp(context)
                isFirebaseAvailable = true
                Log.d(TAG, "Firebase initialized automatically.")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Automatic Firebase init failed, trying dynamic mock setup: ${e.message}")
            try {
                val options = FirebaseOptions.Builder()
                    .setApplicationId("1:1234567890:android:abcdef")
                    .setApiKey("dummy_api_key_for_compilation")
                    .setProjectId("dummy-project-elearning")
                    .build()
                FirebaseApp.initializeApp(context, options)
                isFirebaseAvailable = false
                Log.i(TAG, "Firebase initialized with dummy options. App running in offline/mock mode.")
            } catch (ex: Exception) {
                isFirebaseAvailable = false
                Log.e(TAG, "Failed to initialize Firebase completely: ${ex.message}")
            }
        }
    }

    @JvmStatic
    fun isFirebaseAvailable(): Boolean {
        return isFirebaseAvailable
    }

    @JvmStatic
    fun getAuth(): FirebaseAuth? {
        return try {
            if (isFirebaseAvailable) FirebaseAuth.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun getFirestore(): FirebaseFirestore? {
        return try {
            if (isFirebaseAvailable) FirebaseFirestore.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }
}
