package com.example.playlistmaker.player

import java.util.Locale

object TimeFormatter {
    fun convert(timestamp: Long?): String {
        return timestamp?.takeIf { it > 0 }?.let {
            val totalSeconds = it / 1000
            val min = totalSeconds / 60
            val sec = totalSeconds % 60
            String.format(Locale.getDefault(), "%02d:%02d", min, sec)
        } ?: ""
    }
}