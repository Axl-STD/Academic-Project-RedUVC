package com.example.reduvg

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.reduvg.databinding.ActivityMainBinding
import com.example.reduvg.ui.featured.FeaturedFragment
import com.example.reduvg.ui.feed.FeedFragment
import com.example.reduvg.ui.profile.ProfileFragment
import com.example.reduvg.ui.request.AdminRequestsFragment
import com.example.reduvg.ui.search.SearchFragment
import com.example.reduvg.util.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Redirigir al Login si no hay sesión
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupNavigation()
        
        // Default fragment
        if (savedInstanceState == null) {
            loadFragment(FeedFragment())
        }
    }

    private fun setupNavigation() {
        val user = sessionManager.getUser()
        if (user?.rol == "admin") {
            binding.bottomNavigation.menu.findItem(R.id.nav_requests).isVisible = true
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_feed -> loadFragment(FeedFragment())
                R.id.nav_featured -> loadFragment(FeaturedFragment())
                R.id.nav_search -> loadFragment(SearchFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
                R.id.nav_requests -> loadFragment(AdminRequestsFragment())
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
        return true
    }
}
