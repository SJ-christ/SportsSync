package com.example.sportsync

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.google.android.material.button.MaterialButton

class MatchDetailActivity : AppCompatActivity() {

    private lateinit var match: Match

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_detail)

        // Receive match via Intent
        match = intent.getParcelableExtra("MATCH") ?: run { finish(); return }

        bindViews()
        setupButtons()
    }

    private fun bindViews() {
        // Sport emoji
        val sportEmoji = when (match.sport.lowercase()) {
            "football"   -> "⚽"
            "basketball" -> "🏀"
            "cricket"    -> "🏏"
            "badminton"  -> "🏸"
            "tennis"     -> "🎾"
            else         -> "🎯"
        }
        findViewById<TextView>(R.id.detailSportEmoji).text    = sportEmoji
        findViewById<TextView>(R.id.detailTitle).text         = match.title
        findViewById<TextView>(R.id.detailSportGender).text   = "${match.sport}  ·  ${match.gender}"
        findViewById<TextView>(R.id.detailVenue).text         = match.venue
        findViewById<TextView>(R.id.detailDate).text          = match.date
        findViewById<TextView>(R.id.detailTime).text          = match.time
        findViewById<TextView>(R.id.detailEmail).text         = match.email.ifBlank { "admin@sportsync.com" }
        findViewById<TextView>(R.id.detailTimestampBadge).text = getTimestampLabel(match.date)

        // If already joined, update button
        val alreadyJoined = JoinedMatchesStore.joinedMatches.any { it.title == match.title }
        val joinBtn = findViewById<MaterialButton>(R.id.detailJoinButton)
        if (alreadyJoined) {
            joinBtn.text = "ALREADY JOINED ✓"
            joinBtn.isEnabled = false
            joinBtn.setBackgroundColor(0xFF374151.toInt())
            joinBtn.setTextColor(0xFF9CA3AF.toInt())
        }
    }

    private fun setupButtons() {
        // Back
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // ── OPTIONS MENU (top-right button) ──
        findViewById<ImageButton>(R.id.btnOptions).setOnClickListener { v ->
            showOptionsMenu(v)
        }

        // JOIN
        val joinBtn = findViewById<MaterialButton>(R.id.detailJoinButton)
        joinBtn.setOnClickListener {
            showJoinConfirmationDialog()
        }

        // Share
        findViewById<MaterialButton>(R.id.btnShare).setOnClickListener {
            shareMatch()
        }

        // More Options (popup menu)
        findViewById<MaterialButton>(R.id.btnMoreOptions).setOnClickListener { v ->
            showPopupMenu(v)
        }
    }

    // ── 1. OPTIONS MENU (top right icon) ──────────────────────────────────────
    private fun showOptionsMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.apply {
            add(0, 1, 0, "📤  Share Match")
            add(0, 2, 1, "📋  Copy Details")
            add(0, 3, 2, "🚩  Report Issue")
        }
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> { shareMatch(); true }
                2 -> { copyDetails(); true }
                3 -> { reportMatch(); true }
                else -> false
            }
        }
        popup.show()
    }

    // ── 2. POPUP MENU (More Options button) ───────────────────────────────────
    private fun showPopupMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.apply {
            add(0, 1, 0, "📤  Share")
            add(0, 2, 1, "📋  Copy Details")
            add(0, 3, 2, "📅  Add to Calendar")
            add(0, 4, 3, "🚩  Report")
        }
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> { shareMatch(); true }
                2 -> { copyDetails(); true }
                3 -> { addToCalendar(); true }
                4 -> { reportMatch(); true }
                else -> false
            }
        }
        popup.show()
    }

    // ── 3. JOIN CONFIRMATION DIALOG (AlertDialog) ────────────────────────────
    private fun showJoinConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Join Match?")
            .setMessage(
                "You are about to join:\n\n" +
                        "🏆  ${match.title}\n" +
                        "📍  ${match.venue}\n" +
                        "📅  ${match.date}  ·  ⏰  ${match.time}\n\n" +
                        "Confirm your spot?"
            )
            .setPositiveButton("Yes, Join! ✅") { _, _ ->
                performJoin()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performJoin() {
        JoinedMatchesStore.add(this, match)

        // Add to notifications
        NotificationsFragment.notificationList.add(0,
            NotificationsFragment.NotifItem(
                title = "✅ Joined: ${match.title}",
                body  = "📍 ${match.venue}  ·  📅 ${match.date} at ${match.time}",
                time  = "Just now",
                read  = false
            )
        )

        // Update button state
        val joinBtn = findViewById<MaterialButton>(R.id.detailJoinButton)
        joinBtn.text = "ALREADY JOINED ✓"
        joinBtn.isEnabled = false
        joinBtn.setBackgroundColor(0xFF374151.toInt())
        joinBtn.setTextColor(0xFF9CA3AF.toInt())

        // Show success dialog
        AlertDialog.Builder(this)
            .setTitle("🎉 Joined Successfully!")
            .setMessage(
                "You're in!\n\n" +
                        "🏆  ${match.title}\n" +
                        "📍  ${match.venue}\n" +
                        "📅  ${match.date} at ${match.time}"
            )
            .setPositiveButton("Awesome! ✅") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    private fun shareMatch() {
        val text = "Join me at ${match.title}!\n📍 ${match.venue}\n📅 ${match.date} ⏰ ${match.time}\n\nFind it on SportSync!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Share Match via"))
    }

    private fun copyDetails() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText(
            "Match Details",
            "${match.title} | ${match.venue} | ${match.date} ${match.time}"
        )
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Match details copied!", Toast.LENGTH_SHORT).show()
    }

    private fun addToCalendar() {
        Toast.makeText(this, "Adding to calendar... (integrate Calendar API)", Toast.LENGTH_SHORT).show()
    }

    private fun reportMatch() {
        AlertDialog.Builder(this)
            .setTitle("Report Issue")
            .setItems(arrayOf("Incorrect info", "Spam", "Inappropriate", "Other")) { _, which ->
                val reasons = arrayOf("Incorrect info", "Spam", "Inappropriate", "Other")
                Toast.makeText(this, "Reported as: ${reasons[which]}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getTimestampLabel(dateStr: String): String {
        return try {
            val sdf = java.text.SimpleDateFormat("M/d/yyyy", java.util.Locale.getDefault())
            val matchDate = sdf.parse(dateStr) ?: return dateStr
            val today = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.time
            val tomorrow = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DATE, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.time
            val matchDay = java.util.Calendar.getInstance().apply {
                time = matchDate
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.time
            when {
                matchDay == today    -> "TODAY"
                matchDay == tomorrow -> "TOMORROW"
                matchDay.before(today) -> "PAST"
                else -> dateStr
            }
        } catch (e: Exception) { dateStr }
    }
}