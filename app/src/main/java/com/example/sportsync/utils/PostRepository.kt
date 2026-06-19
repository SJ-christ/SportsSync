package com.example.sportsync.utils

import android.content.Context
import com.example.sportsync.Match
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PostRepository(context: Context) {
    private val prefs = context.getSharedPreferences("SportSyncPosts", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun savePost(match: Match) {
        val posts = getAllPosts().toMutableList()
        posts.add(0, match) // Add new posts to the top
        val json = gson.toJson(posts)
        prefs.edit().putString("admin_posts", json).apply()
    }

    fun getAllPosts(): List<Match> {
        val json = prefs.getString("admin_posts", null) ?: return emptyList()
        val type = object : TypeToken<List<Match>>() {}.type
        return gson.fromJson(json, type)
    }
}
