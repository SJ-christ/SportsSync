package com.example.sportsync.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    
    private val _userLiveData = MutableLiveData<FirebaseUser?>()
    val userLiveData: LiveData<FirebaseUser?> = _userLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    private val _verificationEmailSent = MutableLiveData<Boolean>()
    val verificationEmailSent: LiveData<Boolean> = _verificationEmailSent

    fun register(email: String, pass: String, name: String) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                val user = result.user
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()

                user?.updateProfile(profileUpdates)?.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Send verification email
                        user.sendEmailVerification().addOnCompleteListener { verifyTask ->
                            if (verifyTask.isSuccessful) {
                                auth.signOut() // Sign out until verified
                                _verificationEmailSent.value = true
                            } else {
                                _errorLiveData.value = "Failed to send verification email."
                            }
                        }
                    } else {
                        _errorLiveData.value = "Failed to set display name."
                    }
                }
            }
            .addOnFailureListener { 
                _errorLiveData.value = it.message ?: "Registration failed"
            }
    }

    fun login(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    if (user.isEmailVerified) {
                        _userLiveData.value = user
                    } else {
                        _errorLiveData.value = "Please verify your email address. Check your inbox."
                        auth.signOut()
                    }
                }
            }
            .addOnFailureListener { 
                _errorLiveData.value = it.message ?: "Login failed"
            }
    }
}
