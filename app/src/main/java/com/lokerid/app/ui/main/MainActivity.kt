package com.lokerid.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationBarView
import com.lokerid.app.R
import com.lokerid.app.databinding.ActivityMainBinding
import com.lokerid.app.ui.home.HomeFragment
import com.lokerid.app.ui.jobs.JobsFragment
import com.lokerid.app.ui.pengaturan.PengaturanFragment
import com.lokerid.app.ui.tipskarir.TipsKarirFragment

/**
 * Main Activity with Bottom Navigation
 * Tabs: Home, Jobs, Tips Karir, Pengaturan
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    private val homeFragment by lazy { HomeFragment() }
    private val jobsFragment by lazy { JobsFragment() }
    private val tipsKarirFragment by lazy { TipsKarirFragment() }
    private val pengaturanFragment by lazy { PengaturanFragment() }
    
    private var activeFragment: Fragment = homeFragment
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupFragments()
        setupBottomNavigation()
    }
    
    private fun setupFragments() {
        // Add all fragments to container
        supportFragmentManager.beginTransaction().apply {
            add(R.id.fragment_container, homeFragment, "home")
            add(R.id.fragment_container, jobsFragment, "jobs").hide(jobsFragment)
            add(R.id.fragment_container, tipsKarirFragment, "tips").hide(tipsKarirFragment)
            add(R.id.fragment_container, pengaturanFragment, "settings").hide(pengaturanFragment)
            commit()
        }
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    switchFragment(homeFragment)
                    true
                }
                R.id.nav_jobs -> {
                    switchFragment(jobsFragment)
                    true
                }
                R.id.nav_tips_karir -> {
                    switchFragment(tipsKarirFragment)
                    true
                }
                R.id.nav_pengaturan -> {
                    switchFragment(pengaturanFragment)
                    true
                }
                else -> false
            }
        }
    }
    
    private fun switchFragment(fragment: Fragment) {
        if (fragment == activeFragment) return
        
        supportFragmentManager.beginTransaction().apply {
            hide(activeFragment)
            show(fragment)
            activeFragment = fragment
            commit()
        }
    }
}
