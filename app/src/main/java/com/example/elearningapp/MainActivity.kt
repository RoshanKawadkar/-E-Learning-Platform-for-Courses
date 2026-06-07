package com.example.elearningapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import com.example.elearningapp.databinding.ActivityMainBinding
import com.example.elearningapp.ui.fragments.BookmarksFragment
import com.example.elearningapp.ui.fragments.HomeFragment
import com.example.elearningapp.ui.fragments.LoginFragment
import com.example.elearningapp.ui.fragments.ProfileFragment
import com.example.elearningapp.ui.viewmodel.AuthViewModel
import com.example.elearningapp.ui.viewmodel.CourseViewModel
import com.example.elearningapp.ui.viewmodel.ViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authViewModel: AuthViewModel
    private lateinit var courseViewModel: CourseViewModel
    private var lastEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val factory = ViewModelFactory.getInstance(this)
        authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        // Setup bottom navigation listener
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            val itemId = item.itemId
            if (itemId == R.id.navigation_home) {
                selectedFragment = HomeFragment()
            } else if (itemId == R.id.navigation_bookmarks) {
                selectedFragment = BookmarksFragment()
            } else if (itemId == R.id.navigation_profile) {
                selectedFragment = ProfileFragment()
            }

            if (selectedFragment != null) {
                replaceFragment(selectedFragment, false)
                true
            } else {
                false
            }
        }

        // Observe auth state
        authViewModel.getCurrentUserEmail().observe(this) { email ->
            if (email == null) {
                lastEmail = null
                binding.bottomNavigation.visibility = View.GONE
                // Clear backstack and show LoginFragment
                supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                replaceFragment(LoginFragment(), false)
            } else {
                binding.bottomNavigation.visibility = View.VISIBLE
                if (lastEmail == null) {
                    // Sync with Firebase on first load
                    courseViewModel.syncWithFirebase(email)
                    lastEmail = email
                    // Reset to Home screen
                    binding.bottomNavigation.selectedItemId = R.id.navigation_home
                }
            }
        }
    }

    fun replaceFragment(fragment: Fragment, addToBackStack: Boolean) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_container, fragment)
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }
}
