package com.example.playlistmaker.library

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MediaLibraryPagerAdapter(host: FragmentActivity) : FragmentStateAdapter(host) {

    override fun getItemCount(): Int = 2

    override fun createFragment(idx: Int): Fragment = when (idx) {
        0 -> FavoriteTracksFragment.newInstance()
        else -> PlaylistsFragment.newInstance()
    }
}