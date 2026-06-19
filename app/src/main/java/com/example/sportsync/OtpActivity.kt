package com.example.sportsync

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.sportsync.databinding.ActivityOtpBinding
import com.example.sportsync.utils.SessionManager
import com.example.sportsync.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider

class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private val viewModel: AuthViewModel by viewModels()
    private var verificationId: String? = null
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        verificationId = intent.getStringExtra("VER_ID")
        val email = intent.getStringExtra("EMAIL") ?: ""
        val pass = intent.getStringExtra("PASS") ?: ""
        val name = intent.getStringExtra("NAME") ?: ""

        viewModel.userLiveData.observe(this) { user ->
            if (user != null) {
                // Fixed: Added "ATHLETE" as the userType parameter
                sessionManager.createLoginSession(name, email, "email", "ATHLETE")
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
        }

        binding.verifyBtn.setOnClickListener {
            val code = binding.otpEditText.text.toString()
            if (code.length == 6 && verificationId != null) {
                val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
                signInWithPhoneAuthCredential(credential, email, pass, name)
            } else {
                Toast.makeText(this, "Enter valid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, email: String, pass: String, name: String) {
        // Here we first verify phone, then link/create email user
        // For simplicity in BSc project, we verify phone and then trigger email registration
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // OTP Correct! Now create the Email account
                    viewModel.register(email, pass, name)
                } else {
                    Toast.makeText(this, "Verification Failed", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
