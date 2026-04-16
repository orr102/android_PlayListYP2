package com.example.playlistmaker.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.R
import com.example.playlistmaker.model.Song
import com.example.playlistmaker.search.SongViewHolder

class SongAdapter(
    private val songItems: MutableList<Song>,
    private val onItemSelected: (Song) -> Unit
) : RecyclerView.Adapter<SongViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val layout = LayoutInflater.from(parent.context)
            .inflate(R.layout.view_holder_track, parent, false)
        return SongViewHolder(layout)
    }

    override fun onBindViewHolder(holder: SongViewHolder, pos: Int) {
        val currentItem = songItems[pos]
        holder.bind(currentItem)
        holder.itemView.setOnClickListener { onItemSelected(currentItem) }
    }

    override fun getItemCount(): Int = songItems.size

    fun updateTracks(newList: List<Song>) {
        songItems.apply {
            clear()
            addAll(newList)
        }
        notifyDataSetChanged()
    }
}