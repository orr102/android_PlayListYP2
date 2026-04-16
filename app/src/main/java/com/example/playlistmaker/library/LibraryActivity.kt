package com.example.playlistmaker.library

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.playlistmaker.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class LibraryActivity : AppCompatActivity() {

    private lateinit var tabs: TabLayout
    private lateinit var pager: ViewPager2
    private lateinit var btnReturn: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_library)

        btnReturn = findViewById<ImageButton>(R.id.back_button).apply {
            setOnClickListener { finish() }
        }

        pager = findViewById<ViewPager2>(R.id.view_pager).apply {
            adapter = MediaLibraryPagerAdapter(this@LibraryActivity)
        }

        tabs = findViewById(R.id.tab_layout)

        TabLayoutMediator(tabs, pager) { tab, index ->
            tab.text = when (index) {
                0 -> "Избранные треки"
                else -> "Плейлисты"
            }
        }.attach()
    }
}