package com.example.playlistmaker.settings

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.playlistmaker.R

class SettingsActivity : AppCompatActivity() {

    private lateinit var settingsStorage: SharedPreferences
    private lateinit var themeSwitcher: Switch

    private val SETTINGS_PREF_NAME = "theme_prefs"
    private val NIGHT_MODE_ENABLED = "dark_theme"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initializeTheme()
        setContentView(R.layout.activity_settings)

        settingsStorage = getSharedPreferences(SETTINGS_PREF_NAME, Context.MODE_PRIVATE)

        val backArrow = findViewById<ImageButton>(R.id.back_button)
        val shareSection = findViewById<LinearLayout>(R.id.share_button)
        val supportSection = findViewById<LinearLayout>(R.id.support_button)
        val agreementSection = findViewById<LinearLayout>(R.id.user_agreement_button)
        themeSwitcher = findViewById(R.id.theme_switch)

        themeSwitcher.isChecked = settingsStorage.getBoolean(NIGHT_MODE_ENABLED, false)

        themeSwitcher.setOnCheckedChangeListener { _, isActive ->
            updateThemeRecord(isActive)
            applyThemeMode(isActive)
            recreate()
        }

        backArrow.setOnClickListener { finish() }

        shareSection.setOnClickListener {
            Intent(Intent.ACTION_SEND).run {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getString(R.string.dev_group))
                startActivity(Intent.createChooser(this, null))
            }
        }

        supportSection.setOnClickListener {
            Intent(Intent.ACTION_SENDTO).run {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.dev_email)))
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject)) // Обновлено
                putExtra(Intent.EXTRA_TEXT, getString(R.string.email_body))      // Обновлено
                startActivity(this)
            }
        }

        agreementSection.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.agreement_link))))
        }
    }

    private fun updateThemeRecord(isDark: Boolean) {
        settingsStorage.edit().putBoolean(NIGHT_MODE_ENABLED, isDark).apply()
    }

    private fun initializeTheme() {
        val isDark = getSharedPreferences(SETTINGS_PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(NIGHT_MODE_ENABLED, false)
        applyThemeMode(isDark)
    }

    private fun applyThemeMode(isDark: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}