package com.example.sportsync

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.sportsync.utils.PostRepository
import com.example.sportsync.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var postRepository: PostRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        postRepository = PostRepository(this)
        sessionManager = SessionManager(this)

        val createMatchCard      = findViewById<MaterialCardView>(R.id.createMatchCard)
        val viewMatchesCard      = findViewById<MaterialCardView>(R.id.viewMatchesCard)
        val managePlayersCard    = findViewById<MaterialCardView>(R.id.managePlayersCard)
        val sendNotificationCard = findViewById<MaterialCardView>(R.id.sendNotificationCard)
        val logoutButton         = findViewById<MaterialButton>(R.id.logoutButton)

        createMatchCard.setOnClickListener {
            showCreateMatchDialog()
        }

        viewMatchesCard.setOnClickListener {
            Toast.makeText(this, "View Matches clicked", Toast.LENGTH_SHORT).show()
        }

        managePlayersCard.setOnClickListener {
            Toast.makeText(this, "Manage Players clicked", Toast.LENGTH_SHORT).show()
        }

        sendNotificationCard.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }

        // ✅ LOGOUT: signs out from Firebase + clears local session + goes to login
        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()          // clears Firebase auth token
            sessionManager.logoutUser()                   // clears SharedPreferences session
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showCreateMatchDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_match, null)

        val matchTitleEditText   = dialogView.findViewById<EditText>(R.id.matchTitleEditText)
        val venueEditText        = dialogView.findViewById<EditText>(R.id.venueEditText)
        val sportRadioGroup      = dialogView.findViewById<RadioGroup>(R.id.sportRadioGroup)
        val genderRadioGroup     = dialogView.findViewById<RadioGroup>(R.id.genderRadioGroup)
        val privateMatchCheckBox = dialogView.findViewById<CheckBox>(R.id.privateMatchCheckBox)
        val dateEditText         = dialogView.findViewById<EditText>(R.id.dateEditText)
        val timeEditText         = dialogView.findViewById<EditText>(R.id.timeEditText)
        val emailEditText        = dialogView.findViewById<EditText>(R.id.emailEditText)
        val cancelButton         = dialogView.findViewById<Button>(R.id.cancelButton)
        val createMatchButton    = dialogView.findViewById<Button>(R.id.createMatchButton)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                dateEditText.setText("$day/${month + 1}/$year")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        timeEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                timeEditText.setText(String.format("%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }

        cancelButton.setOnClickListener { dialog.dismiss() }

        createMatchButton.setOnClickListener {
            val title  = matchTitleEditText.text.toString().trim()
            val venue  = venueEditText.text.toString().trim()

            val selectedSportId = sportRadioGroup.checkedRadioButtonId
            val sport = if (selectedSportId != -1)
                dialogView.findViewById<RadioButton>(selectedSportId).text.toString()
            else "Any Sport"

            val selectedGenderId = genderRadioGroup.checkedRadioButtonId
            val gender = if (selectedGenderId != -1)
                dialogView.findViewById<RadioButton>(selectedGenderId).text.toString()
            else "Mixed"

            if (title.isNotEmpty() && venue.isNotEmpty()) {
                val match = Match(
                    title     = title,
                    venue     = venue,
                    sport     = sport,
                    gender    = gender,
                    isPrivate = privateMatchCheckBox.isChecked,
                    date      = dateEditText.text.toString(),
                    time      = timeEditText.text.toString(),
                    email     = emailEditText.text.toString()
                )

                postRepository.savePost(match)
                Toast.makeText(this, "Match Created! Users will see it in Events.", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please fill in the Title and Venue fields.", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }
}