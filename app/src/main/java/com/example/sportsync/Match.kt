package com.example.sportsync

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Match(
    val title: String,
    val venue: String,
    val sport: String,
    val gender: String,
    val isPrivate: Boolean,
    val date: String,
    val time: String,
    val email: String
) : Parcelable
