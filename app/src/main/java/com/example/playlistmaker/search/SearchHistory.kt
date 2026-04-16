package com.example.playlistmaker.search

import android.content.Context
import com.example.playlistmaker.model.Song
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SearchHistory(context: Context) {

    private val sharedPrefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)
    private val gsonParser = Gson()

    companion object {
        private const val STORAGE_KEY = "history_list"
        private const val MAX_ITEMS = 10
    }

    fun saveTrack(song: Song) {
        val historyList = getHistory().toMutableList()

        historyList.removeAll { it.uid == song.uid }
        historyList.add(0, song)

        if (historyList.size > MAX_ITEMS) {
            historyList.removeAt(historyList.lastIndex)
        }

        sharedPrefs.edit().putString(STORAGE_KEY, gsonParser.toJson(historyList)).apply()
    }

    fun getHistory(): List<Song> {
        val jsonString = sharedPrefs.getString(STORAGE_KEY, null) ?: return emptyList()
        val listType = object : TypeToken<List<Song>>() {}.type
        return gsonParser.fromJson(jsonString, listType) ?: emptyList()
    }

    fun clear() {
        sharedPrefs.edit().remove(STORAGE_KEY).apply()
    }
}