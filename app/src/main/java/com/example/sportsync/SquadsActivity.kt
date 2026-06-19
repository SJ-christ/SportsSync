package com.example.sportsync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class SquadsActivity : AppCompatActivity() {

    data class Squad(
        val name: String, val sport: String,
        val members: Int, val max: Int,
        val level: String, val open: Boolean
    )

    private val squads = listOf(
        Squad("FC Warriors",        "Football",   9,  11, "Intermediate", true),
        Squad("Slam Dunkers",       "Basketball", 4,  5,  "Advanced",     true),
        Squad("Weekend Cricketers", "Cricket",    14, 15, "Beginner",     false),
        Squad("Shuttlers United",   "Badminton",  5,  8,  "Intermediate", true),
        Squad("Tennis Aces",        "Tennis",     3,  6,  "Advanced",     true)
    )

    private fun sportEmoji(sport: String) = when (sport.lowercase()) {
        "football"   -> "⚽"
        "basketball" -> "🏀"
        "cricket"    -> "🏏"
        "badminton"  -> "🏸"
        "tennis"     -> "🎾"
        else         -> "🎯"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_squads)

        findViewById<RecyclerView>(R.id.squadsRecyclerView).apply {
            layoutManager = LinearLayoutManager(this@SquadsActivity)
            adapter = SquadAdapter(squads)
        }

        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    inner class SquadAdapter(private val items: List<Squad>) :
        RecyclerView.Adapter<SquadAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val accentBar:    View          = view.findViewById(R.id.squadAccentBar)
            val emoji:        TextView      = view.findViewById(R.id.squadEmoji)
            val memberCount:  TextView      = view.findViewById(R.id.squadMemberCount)
            val name:         TextView      = view.findViewById(R.id.squadName)
            val sport:        TextView      = view.findViewById(R.id.squadSport)
            val level:        TextView      = view.findViewById(R.id.squadLevel)
            val statusBadge:  TextView      = view.findViewById(R.id.squadStatusBadge)
            val spotsLabel:   TextView      = view.findViewById(R.id.squadSpotsLabel)
            val membersLabel: TextView      = view.findViewById(R.id.squadMembersLabel)
            val progressBar:  ProgressBar   = view.findViewById(R.id.squadProgressBar)
            val joinBtn:      MaterialButton = view.findViewById(R.id.btnJoinSquad)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_squad, parent, false))

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val s = items[position]
            val spotsLeft = s.max - s.members
            val pct       = (s.members.toFloat() / s.max * 100).toInt()

            holder.emoji.text        = sportEmoji(s.sport)
            holder.memberCount.text  = "${s.members}/${s.max}"
            holder.name.text         = s.name
            holder.sport.text        = s.sport
            holder.level.text        = s.level
            holder.membersLabel.text = "${s.members} / ${s.max} members"
            holder.progressBar.progress = pct

            if (s.open) {
                holder.statusBadge.text = "OPEN"
                holder.statusBadge.setTextColor(0xFF10B981.toInt())
                holder.statusBadge.setBackgroundColor(0xFF0F2D25.toInt())
                holder.spotsLabel.text = "$spotsLeft spot${if (spotsLeft != 1) "s" else ""} left"
                holder.spotsLabel.setTextColor(0xFFA78BFA.toInt())
                holder.accentBar.setBackgroundColor(0xFF7C3AED.toInt())
                holder.progressBar.progressTintList =
                    android.content.res.ColorStateList.valueOf(0xFF7C3AED.toInt())
                holder.joinBtn.text = "REQUEST TO JOIN"
                holder.joinBtn.isEnabled = true
                holder.joinBtn.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(0xFF7C3AED.toInt())
                holder.joinBtn.setOnClickListener {
                    AlertDialog.Builder(this@SquadsActivity)
                        .setTitle("Join ${s.name}?")
                        .setMessage(
                            "${sportEmoji(s.sport)}  ${s.sport}  ·  ${s.level}\n" +
                                    "👥  ${s.members} / ${s.max} members  ·  $spotsLeft spot${if (spotsLeft != 1) "s" else ""} left\n\n" +
                                    "Send a join request to the squad admin?"
                        )
                        .setPositiveButton("Send Request ✅") { _, _ ->
                            Toast.makeText(
                                this@SquadsActivity,
                                "✅ Request sent to ${s.name}! Admin will approve shortly.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            } else {
                holder.statusBadge.text = "FULL"
                holder.statusBadge.setTextColor(0xFFEF4444.toInt())
                holder.statusBadge.setBackgroundColor(0xFF2D0A0A.toInt())
                holder.spotsLabel.text = "Squad is Full"
                holder.spotsLabel.setTextColor(0xFFEF4444.toInt())
                holder.accentBar.setBackgroundColor(0xFFEF4444.toInt())
                holder.progressBar.progressTintList =
                    android.content.res.ColorStateList.valueOf(0xFFEF4444.toInt())
                holder.joinBtn.text = "SQUAD FULL"
                holder.joinBtn.isEnabled = false
                holder.joinBtn.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(0xFF374151.toInt())
            }
        }
    }
}