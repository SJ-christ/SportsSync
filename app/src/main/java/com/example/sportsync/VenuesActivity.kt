package com.example.sportsync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class VenuesActivity : AppCompatActivity() {

    data class Venue(
        val name: String, val sport: String, val location: String,
        val price: String, val rating: String, val availability: String,
        val emoji: String
    )

    private val venues = listOf(
        Venue("Green Park Turf",     "Football",   "Koramangala", "₹1200/hr", "4.8", "Available Today",  "⚽"),
        Venue("SportZone Arena",     "Badminton",  "Indiranagar",  "₹400/hr",  "4.6", "2 slots left",     "🏸"),
        Venue("Victory Ground",      "Cricket",    "Whitefield",   "₹2000/hr", "4.9", "Booked Today",     "🏏"),
        Venue("City Sports Complex", "Basketball", "JP Nagar",     "₹800/hr",  "4.7", "Available",        "🏀"),
        Venue("Elite Tennis Club",   "Tennis",     "Indiranagar",  "₹1500/hr", "5.0", "3 slots left",     "🎾")
    )

    private val timeSlots = arrayOf("6:00 AM", "8:00 AM", "10:00 AM", "4:00 PM", "6:00 PM", "8:00 PM")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_venues)

        findViewById<RecyclerView>(R.id.venuesRecyclerView).apply {
            layoutManager = LinearLayoutManager(this@VenuesActivity)
            adapter = VenueAdapter(venues)
        }

        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    inner class VenueAdapter(private val items: List<Venue>) :
        RecyclerView.Adapter<VenueAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val accentBar:    View          = view.findViewById(R.id.venueAccentBar)
            val emoji:        TextView      = view.findViewById(R.id.venueEmoji)
            val name:         TextView      = view.findViewById(R.id.venueName)
            val location:     TextView      = view.findViewById(R.id.venueLocation)
            val sport:        TextView      = view.findViewById(R.id.venueSport)
            val rating:       TextView      = view.findViewById(R.id.venueRating)
            val price:        TextView      = view.findViewById(R.id.venuePrice)
            val availability: TextView      = view.findViewById(R.id.venueAvailability)
            val bookBtn:      MaterialButton = view.findViewById(R.id.btnBookVenue)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_venue, parent, false))

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val v = items[position]
            val isBooked = v.availability == "Booked Today"

            holder.emoji.text        = v.emoji
            holder.name.text         = v.name
            holder.location.text     = v.location
            holder.sport.text        = v.sport
            holder.rating.text       = "⭐ ${v.rating}"
            holder.price.text        = v.price
            holder.availability.text = v.availability

            // Availability color
            val availColor = when {
                isBooked                              -> 0xFFEF4444.toInt()
                v.availability.contains("left")       -> 0xFFF59E0B.toInt()
                else                                  -> 0xFF10B981.toInt()
            }
            val availBg = when {
                isBooked                              -> 0xFF2D0A0A.toInt()
                v.availability.contains("left")       -> 0xFF2D1A00.toInt()
                else                                  -> 0xFF0F2D25.toInt()
            }
            holder.availability.setTextColor(availColor)
            holder.availability.setBackgroundColor(availBg)

            // Button state
            if (isBooked) {
                holder.bookBtn.text = "NOT AVAILABLE"
                holder.bookBtn.isEnabled = false
                (holder.bookBtn as? MaterialButton)?.let {
                    it.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF374151.toInt())
                }
                holder.accentBar.setBackgroundColor(0xFF374151.toInt())
            } else {
                holder.bookBtn.text = "BOOK VENUE"
                holder.bookBtn.isEnabled = true
                (holder.bookBtn as? MaterialButton)?.let {
                    it.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF0D9488.toInt())
                }
                holder.accentBar.setBackgroundColor(0xFF0D9488.toInt())
                holder.bookBtn.setOnClickListener {
                    var selectedSlot = 0
                    AlertDialog.Builder(this@VenuesActivity)
                        .setTitle("📅 Select Time Slot")
                        .setMessage("Booking: ${v.name}\n📍 ${v.location}  ·  ${v.price}")
                        .setSingleChoiceItems(timeSlots, 0) { _, which -> selectedSlot = which }
                        .setPositiveButton("Confirm ✅") { _, _ ->
                            Toast.makeText(
                                this@VenuesActivity,
                                "✅ Booked! ${v.name} at ${timeSlots[selectedSlot]}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
        }
    }
}