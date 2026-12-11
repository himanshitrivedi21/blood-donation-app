package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class DonorDashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donor_dashboard)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)

        // Set Toolbar
        setSupportActionBar(toolbar)

        // Important 👇
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)

        // Drawer Toggle
        toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Drawer Click Handling
        navView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                }

                R.id.nav_request_donation -> {
                    startActivity(Intent(this, InstructionsActivity::class.java))
                }

                R.id.nav_my_requests -> {
                    startActivity(Intent(this, MyRequestsActivity::class.java))
                }

                R.id.nav_history -> {
                    startActivity(Intent(this, DonationHistoryActivity::class.java))
                }

                R.id.nav_reports -> {
                    startActivity(Intent(this, MedicalReportsActivity::class.java))
                }

                R.id.nav_profile -> {
                    startActivity(Intent(this, DonorDetailsActivity::class.java))
                }

                R.id.nav_logout -> {
                    finish()
                }
            }

            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    // 🔥 THIS FIXES CLICK ISSUE
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}

