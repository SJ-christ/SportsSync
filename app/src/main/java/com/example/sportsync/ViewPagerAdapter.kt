package com.example.sportsync

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private var profileFragment: ProfileFragment? = null

    fun setProfileFragment(fragment: ProfileFragment) {
        profileFragment = fragment
    }

    override fun getItemCount(): Int {
        return 4 // Home, Events, Notifications, Profile
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> EventsFragment()
            2 -> NotificationsFragment()
            3 -> profileFragment ?: ProfileFragment()
            else -> throw IllegalArgumentException("Invalid position")
        }
    }
}
