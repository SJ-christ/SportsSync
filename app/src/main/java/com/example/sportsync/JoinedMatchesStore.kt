package com.example.sportsync

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Singleton — persists joined matches across app restarts via SharedPreferences
object JoinedMatchesStore {

    val joinedMatches = mutableListOf<Match>()

    private const val PREFS_NAME = "SportSyncJoined"
    private const val KEY_JOINED  = "joined_matches"
    private val gson = Gson()

    /** Call once at app start (e.g. in EventsFragment.onViewCreated) */
    fun load(context: Context) {
        if (joinedMatches.isNotEmpty()) return   // already loaded
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json  = prefs.getString(KEY_JOINED, null) ?: return
        val type  = object : TypeToken<List<Match>>() {}.type
        val saved: List<Match> = gson.fromJson(json, type)
        joinedMatches.addAll(saved)
    }

    /** Call every time a new match is joined */
    fun add(context: Context, match: Match) {
        if (joinedMatches.none { it.title == match.title }) {
            joinedMatches.add(0, match)
            save(context)
        }
    }

    private fun save(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_JOINED, gson.toJson(joinedMatches)).apply()
    }
}