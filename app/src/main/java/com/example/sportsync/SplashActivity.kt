package com.example.sportsync

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sportsync.utils.SessionManager
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        proceedToNext()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkPermissions()
        }, 2500)
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            proceedToNext()
        } else {
            requestPermissionLauncher.launch(permissions)
        }
    }

    private fun proceedToNext() {
        val sessionManager = SessionManager(this)
        val auth = FirebaseAuth.getInstance()

        if (sessionManager.isLoggedIn()) {
            val userType = sessionManager.getUserType()
            if (userType == "ADMIN") {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            } else {
                if (auth.currentUser != null) {
                    startActivity(Intent(this, HomeActivity::class.java))
                } else {
                    sessionManager.logoutUser()
                    startActivity(Intent(this, GetStartedActivity::class.java))  // fixed
                }
            }
        } else {
            startActivity(Intent(this, GetStartedActivity::class.java))  // fixed
        }
        finish()
    }
}