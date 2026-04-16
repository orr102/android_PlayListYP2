package com.example.playlistmaker

import android.content.Context
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import com.example.playlistmaker.library.LibraryActivity
import com.example.playlistmaker.search.FindTracksActivity
import com.example.playlistmaker.settings.SettingsActivity

class MainActivity : AppCompatActivity() {

    private val PREF_NAME = "theme_prefs"
    private val THEME_TOKEN = "dark_theme"
    private val REQ_CODE_CONF = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        initTheme()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        findViewById<MaterialButton>(R.id.search_button).setOnClickListener {
            Intent(this, FindTracksActivity::class.java).run { startActivity(this) }
        }

        findViewById<MaterialButton>(R.id.media_button).setOnClickListener {
            Intent(this, LibraryActivity::class.java).run { startActivity(this) }
        }

        findViewById<MaterialButton>(R.id.settings_button).setOnClickListener {
            startActivityForResult(Intent(this, SettingsActivity::class.java), REQ_CODE_CONF)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_CODE_CONF) {
            syncThemeState()
        }
    }

    override fun onResume() {
        super.onResume()
        syncThemeState()
    }

    private fun initTheme() {
        val isNightMode = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(THEME_TOKEN, false)

        AppCompatDelegate.setDefaultNightMode(
            if (isNightMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private fun syncThemeState() {
        val storage = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val targetDark = storage.getBoolean(THEME_TOKEN, false)

        val currentMode = AppCompatDelegate.getDefaultNightMode()
        val isUiDark = when (currentMode) {
            AppCompatDelegate.MODE_NIGHT_YES -> true
            AppCompatDelegate.MODE_NIGHT_NO -> false
            else -> {
                val uiMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }

        if (targetDark != isUiDark) {
            initTheme()
            recreate()
        }
    }
}