package com.example.sportsync

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class MatchAdapter(
    private val matches: MutableList<Match>,
    private val onJoinClick: (Match) -> Unit
) : RecyclerView.Adapter<MatchAdapter.MatchViewHolder>() {

    private val joinedSet = mutableSetOf<String>()

    // Pre-populate joinedSet from persisted store on creation
    init {
        JoinedMatchesStore.joinedMatches.forEach { joinedSet.add(it.title) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_match, parent, false)
        return MatchViewHolder(view)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        val match = matches[position]
        holder.bind(match, joinedSet.contains(match.title))
    }

    override fun getItemCount() = matches.size

    fun updateMatches(newMatches: MutableList<Match>) {
        // Sync joinedSet with store before refreshing
        joinedSet.clear()
        JoinedMatchesStore.joinedMatches.forEach { joinedSet.add(it.title) }
        matches.clear()
        matches.addAll(newMatches)
        notifyDataSetChanged()
    }

    fun addMatch(match: Match) {
        matches.add(0, match)
        notifyItemInserted(0)
    }

    inner class MatchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val titleView:       TextView       = itemView.findViewById(R.id.matchTitleTextView)
        private val sportIconText:   TextView       = itemView.findViewById(R.id.sportIconText)
        private val sportGenderView: TextView       = itemView.findViewById(R.id.sportGenderTextView)
        private val venueView:       TextView       = itemView.findViewById(R.id.venueTextView)
        private val dateView:        TextView       = itemView.findViewById(R.id.dateTextView)
        private val timeView:        TextView       = itemView.findViewById(R.id.timeTextView)
        private val joinButton:      MaterialButton = itemView.findViewById(R.id.joinButton)
        private val joinedBadge:     TextView       = itemView.findViewById(R.id.joinedBadge)
        private val timestampBadge:  TextView       = itemView.findViewById(R.id.timestampBadge)

        fun bind(match: Match, isJoined: Boolean) {
            titleView.text       = match.title
            venueView.text       = match.venue
            dateView.text        = match.date
            timeView.text        = match.time
            sportGenderView.text = "${match.sport}  ·  ${match.gender}"

            sportIconText.text = when (match.sport.lowercase()) {
                "football"   -> "⚽"
                "basketball" -> "🏀"
                "cricket"    -> "🏏"
                "badminton"  -> "🏸"
                "tennis"     -> "🎾"
                else         -> "🎯"
            }

            // ── Real timestamp label ──
            val label = getTimestampLabel(match.date)
            timestampBadge.text = label
            timestampBadge.setBackgroundColor(
                when (label) {
                    "TODAY"    -> 0xFF10B981.toInt()   // green
                    "TOMORROW" -> 0xFFF59E0B.toInt()   // orange
                    "PAST"     -> 0xFF6B7280.toInt()   // grey
                    else       -> 0xFF3B82F6.toInt()   // blue
                }
            )

            // ── Joined state ──
            if (isJoined) {
                joinButton.text = "JOINED ✓"
                joinButton.isEnabled = false
                joinButton.setBackgroundColor(0xFF374151.toInt())
                joinButton.setTextColor(0xFF9CA3AF.toInt())
                joinedBadge.visibility = View.VISIBLE
            } else {
                joinButton.text = "VIEW DETAILS & JOIN"
                joinButton.isEnabled = true
                joinButton.setBackgroundColor(0xFFF59E0B.toInt())
                joinButton.setTextColor(0xFF1F2937.toInt())
                joinedBadge.visibility = View.GONE
            }

            // ── Tap card → open MatchDetailActivity ──
            itemView.setOnClickListener {
                val ctx = itemView.context
                val intent = Intent(ctx, MatchDetailActivity::class.java)
                intent.putExtra("MATCH", match)
                ctx.startActivity(intent)
            }

            // ── Long press → CONTEXT MENU ──
            itemView.setOnLongClickListener {
                showContextMenu(itemView, match, isJoined)
                true
            }

            // ── JOIN button → open detail page ──
            joinButton.setOnClickListener {
                val ctx = itemView.context
                val intent = Intent(ctx, MatchDetailActivity::class.java)
                intent.putExtra("MATCH", match)
                ctx.startActivity(intent)
            }
        }

        // ── 3. CONTEXT MENU on long press ────────────────────────────────────
        private fun showContextMenu(anchor: View, match: Match, isJoined: Boolean) {
            val popup = PopupMenu(anchor.context, anchor)
            popup.menu.apply {
                if (!isJoined) add(0, 1, 0, "✅  Join Match")
                add(0, 2, 1, "ℹ️  View Details")
                add(0, 3, 2, "📤  Share")
                add(0, 4, 3, "📋  Copy Info")
                add(0, 5, 4, "🚩  Report")
            }
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        // Join directly from context menu
                        joinedSet.add(match.title)
                        JoinedMatchesStore.add(anchor.context, match)
                        notifyItemChanged(adapterPosition)
                        onJoinClick(match)
                        true
                    }
                    2 -> {
                        val intent = Intent(anchor.context, MatchDetailActivity::class.java)
                        intent.putExtra("MATCH", match)
                        anchor.context.startActivity(intent)
                        true
                    }
                    3 -> {
                        val text = "Join me at ${match.title}!\n📍 ${match.venue}\n📅 ${match.date} ⏰ ${match.time}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
                        }
                        anchor.context.startActivity(Intent.createChooser(intent, "Share Match"))
                        true
                    }
                    4 -> {
                        val clipboard = anchor.context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Match", "${match.title} | ${match.venue} | ${match.date}"))
                        Toast.makeText(anchor.context, "Copied!", Toast.LENGTH_SHORT).show()
                        true
                    }
                    5 -> {
                        Toast.makeText(anchor.context, "Match reported. Thank you!", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        private fun getTimestampLabel(dateStr: String): String {
            return try {
                val sdf = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
                val matchDate = sdf.parse(dateStr) ?: return dateStr
                val cal = Calendar.getInstance()
                val todayCal = cal.clone() as Calendar
                todayCal.set(Calendar.HOUR_OF_DAY, 0); todayCal.set(Calendar.MINUTE, 0)
                todayCal.set(Calendar.SECOND, 0); todayCal.set(Calendar.MILLISECOND, 0)

                val tomorrowCal = cal.clone() as Calendar
                tomorrowCal.add(Calendar.DATE, 1)
                tomorrowCal.set(Calendar.HOUR_OF_DAY, 0); tomorrowCal.set(Calendar.MINUTE, 0)
                tomorrowCal.set(Calendar.SECOND, 0); tomorrowCal.set(Calendar.MILLISECOND, 0)

                val matchCal = Calendar.getInstance().apply { time = matchDate
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }

                when {
                    matchCal.time == todayCal.time    -> "TODAY"
                    matchCal.time == tomorrowCal.time -> "TOMORROW"
                    matchCal.time.before(todayCal.time) -> "PAST"
                    else -> dateStr
                }
            } catch (e: Exception) { dateStr }
        }
    }
}