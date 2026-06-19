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

class TrainersActivity : AppCompatActivity() {

    data class Trainer(
        val name: String, val sport: String, val rating: String,
        val price: String, val experience: String, val bio: String,
        val emoji: String
    )

    private val trainers = listOf(
        Trainer("Arjun Mehta",  "Football",   "4.9", "₹800/hr",  "8 yrs",  "Ex-ISL academy coach. Specialises in attacking play and fitness drills.", "⚽"),
        Trainer("Priya Sharma", "Badminton",  "4.7", "₹600/hr",  "5 yrs",  "State-level player. Trains all levels from beginner to competitive.", "🏸"),
        Trainer("Rohan Das",    "Basketball", "4.8", "₹750/hr",  "6 yrs",  "College team captain. Focus on dribbling, defence and court vision.", "🏀"),
        Trainer("Sneha Pillai", "Cricket",    "4.6", "₹700/hr",  "7 yrs",  "District-level all-rounder. Specialises in batting and spin bowling.", "🏏"),
        Trainer("Karan Nair",   "Tennis",     "4.9", "₹900/hr",  "10 yrs", "ATP-ranked junior player turned coach. Serves, volleys, and match play.", "🎾")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trainers)

        findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.trainersRecyclerView).apply {
            layoutManager = LinearLayoutManager(this@TrainersActivity)
            adapter = TrainerAdapter(trainers)
        }

        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    inner class TrainerAdapter(private val items: List<Trainer>) :
        RecyclerView.Adapter<TrainerAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val initials: TextView       = view.findViewById(R.id.trainerInitials)
            val name:     TextView       = view.findViewById(R.id.trainerName)
            val sport:    TextView       = view.findViewById(R.id.trainerSport)
            val rating:   TextView       = view.findViewById(R.id.trainerRating)
            val price:    TextView       = view.findViewById(R.id.trainerPrice)
            val exp:      TextView       = view.findViewById(R.id.trainerExp)
            val bio:      TextView       = view.findViewById(R.id.trainerBio)
            val bookBtn:  MaterialButton = view.findViewById(R.id.btnBook)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_trainer, parent, false))

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val t = items[position]
            // Initials from name
            val parts = t.name.split(" ")
            holder.initials.text = if (parts.size >= 2) "${parts[0][0]}${parts[1][0]}" else t.name.take(2)
            holder.name.text    = t.name
            holder.sport.text   = "${t.emoji} ${t.sport}"
            holder.rating.text  = "⭐ ${t.rating}"
            holder.price.text   = t.price
            holder.exp.text     = "${t.experience} exp"
            holder.bio.text     = t.bio

            holder.bookBtn.setOnClickListener {
                AlertDialog.Builder(this@TrainersActivity)
                    .setTitle("Book ${t.name}?")
                    .setMessage(
                        "${t.emoji}  ${t.sport} Coaching\n\n" +
                                "💰 Price: ${t.price}\n" +
                                "🏅 Rating: ⭐ ${t.rating}\n" +
                                "📅 Experience: ${t.experience}\n\n" +
                                "\"${t.bio}\"\n\n" +
                                "Confirm your booking?"
                    )
                    .setPositiveButton("Confirm Booking ✅") { _, _ ->
                        Toast.makeText(
                            this@TrainersActivity,
                            "✅ Booked! ${t.name} will contact you shortly.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }
}