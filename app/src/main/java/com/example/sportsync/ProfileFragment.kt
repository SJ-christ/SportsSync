package com.example.sportsync

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.sportsync.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private lateinit var profileNameTextView:          TextView
    private lateinit var profileBioTextView:           TextView
    private lateinit var profileFavoriteSportTextView: TextView
    private lateinit var profileSkillLevelTextView:    TextView
    private lateinit var statMatchesCount:             TextView
    private lateinit var statSportsCount:              TextView
    private lateinit var statVenuesCount:              TextView
    private lateinit var upcomingCountBadge:           TextView
    private lateinit var upcomingEmptyLayout:          LinearLayout
    private lateinit var upcomingMatchesContainer:     LinearLayout

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val newName          = it.getStringExtra("NEW_NAME")
                val newBio           = it.getStringExtra("NEW_BIO")
                val newFavoriteSport = it.getStringExtra("NEW_FAVORITE_SPORT")
                val newSkillLevel    = it.getStringExtra("NEW_SKILL_LEVEL")

                if (newName          != null) profileNameTextView.text          = newName
                if (newBio           != null) profileBioTextView.text           = newBio
                if (newFavoriteSport != null) profileFavoriteSportTextView.text = "⚽  $newFavoriteSport"
                if (newSkillLevel    != null) profileSkillLevelTextView.text    = newSkillLevel
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind all views
        profileNameTextView          = view.findViewById(R.id.profile_name)
        profileBioTextView           = view.findViewById(R.id.profile_bio)
        profileFavoriteSportTextView = view.findViewById(R.id.profile_favorite_sport)
        profileSkillLevelTextView    = view.findViewById(R.id.profile_skill_level)
        statMatchesCount             = view.findViewById(R.id.stat_matches_count)
        statSportsCount              = view.findViewById(R.id.stat_sports_count)
        statVenuesCount              = view.findViewById(R.id.stat_venues_count)
        upcomingCountBadge           = view.findViewById(R.id.upcoming_count_badge)
        upcomingEmptyLayout          = view.findViewById(R.id.upcoming_empty_layout)
        upcomingMatchesContainer     = view.findViewById(R.id.upcoming_matches_container)

        // Load session data
        val sessionManager = SessionManager(requireContext())
        val username = arguments?.getString("USERNAME") ?: sessionManager.getUserName() ?: "Athlete"
        profileNameTextView.text = username

        // Edit profile
        view.findViewById<MaterialButton>(R.id.edit_profile_button).setOnClickListener {
            editProfileLauncher.launch(Intent(requireActivity(), CreateProfileActivity::class.java))
        }

        // Logout
        view.findViewById<MaterialButton>(R.id.logout_button).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            sessionManager.logoutUser()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    // Fires every time user switches to Profile tab — always shows latest data
    override fun onResume() {
        super.onResume()
        loadUpcomingMatches()
    }

    private fun loadUpcomingMatches() {
        val joined = JoinedMatchesStore.joinedMatches

        // Update stat counters
        statMatchesCount.text   = joined.size.toString()
        statSportsCount.text    = joined.map { it.sport }.distinct().size.toString()
        statVenuesCount.text    = joined.map { it.venue }.distinct().size.toString()
        upcomingCountBadge.text = joined.size.toString()

        if (joined.isEmpty()) {
            upcomingEmptyLayout.visibility      = View.VISIBLE
            upcomingMatchesContainer.visibility = View.GONE
            return
        }

        upcomingEmptyLayout.visibility      = View.GONE
        upcomingMatchesContainer.visibility = View.VISIBLE

        upcomingMatchesContainer.removeAllViews()
        joined.forEach { match ->
            upcomingMatchesContainer.addView(buildMatchCard(match))
        }
    }

    private fun buildMatchCard(match: Match): CardView {
        val dp = resources.displayMetrics.density

        val card = CardView(requireContext()).apply {
            radius        = (20 * dp)
            cardElevation = (6 * dp)
            setCardBackgroundColor(0xFF2D3748.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (16 * dp).toInt() }
        }

        val outer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Orange top accent bar
        val topBar = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (5 * dp).toInt()
            )
            setBackgroundColor(0xFFF59E0B.toInt())
        }

        val content = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (18 * dp).toInt()
            setPadding(pad, pad, pad, pad)
        }

        // ── Title row: emoji + name + sport/gender ──
        val titleRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (12 * dp).toInt() }
        }

        val sportEmoji = when (match.sport.lowercase()) {
            "football"   -> "⚽"
            "basketball" -> "🏀"
            "cricket"    -> "🏏"
            "badminton"  -> "🏸"
            "tennis"     -> "🎾"
            else         -> "🎯"
        }

        val emojiSize = (44 * dp).toInt()
        val emojiView = TextView(requireContext()).apply {
            text      = sportEmoji
            textSize  = 20f
            gravity   = Gravity.CENTER
            setBackgroundColor(0x1AF59E0B)
            layoutParams = LinearLayout.LayoutParams(emojiSize, emojiSize).also {
                it.marginEnd = (12 * dp).toInt()
            }
        }

        val titleCol = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleText = TextView(requireContext()).apply {
            text      = match.title
            textSize  = 15f
            setTextColor(0xFFFFFFFF.toInt())
            typeface  = resources.getFont(R.font.audiowide)
            maxLines  = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        val sportGenderText = TextView(requireContext()).apply {
            text      = "${match.sport}  ·  ${match.gender}"
            textSize  = 12f
            setTextColor(0xFFF59E0B.toInt())
            setTypeface(resources.getFont(R.font.montserrat), Typeface.BOLD)
            setPadding(0, (3 * dp).toInt(), 0, 0)
        }

        titleCol.addView(titleText)
        titleCol.addView(sportGenderText)
        titleRow.addView(emojiView)
        titleRow.addView(titleCol)

        // ── Divider ──
        val divider = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (1 * dp).toInt()
            ).also {
                it.topMargin    = (4 * dp).toInt()
                it.bottomMargin = (12 * dp).toInt()
            }
            setBackgroundColor(0xFF3D4A5C.toInt())
        }

        // ── Venue row ──
        val venueRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (8 * dp).toInt() }
        }

        val vIcon = TextView(requireContext()).apply {
            text     = "📍"
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(
                (22 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val vText = TextView(requireContext()).apply {
            text     = match.venue
            textSize = 13f
            setTextColor(0xFFD1D5DB.toInt())
            setTypeface(resources.getFont(R.font.montserrat), Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).also {
                it.marginStart = (6 * dp).toInt()
            }
        }

        venueRow.addView(vIcon)
        venueRow.addView(vText)

        // ── Date + Time row ──
        val dtRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER_VERTICAL
        }

        val dIcon = TextView(requireContext()).apply {
            text     = "📅"
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams((22 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        val dText = TextView(requireContext()).apply {
            text     = match.date
            textSize = 13f
            setTextColor(0xFFD1D5DB.toInt())
            setTypeface(resources.getFont(R.font.montserrat), Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).also {
                it.marginStart = (6 * dp).toInt()
            }
        }
        val tIcon = TextView(requireContext()).apply {
            text     = "⏰"
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams((22 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT).also {
                it.marginStart = (12 * dp).toInt()
            }
        }
        val tText = TextView(requireContext()).apply {
            text     = match.time
            textSize = 13f
            setTextColor(0xFFD1D5DB.toInt())
            setTypeface(resources.getFont(R.font.montserrat), Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
                it.marginStart = (6 * dp).toInt()
            }
        }

        dtRow.addView(dIcon)
        dtRow.addView(dText)
        dtRow.addView(tIcon)
        dtRow.addView(tText)

        content.addView(titleRow)
        content.addView(divider)
        content.addView(venueRow)
        content.addView(dtRow)

        outer.addView(topBar)
        outer.addView(content)
        card.addView(outer)
        return card
    }
}