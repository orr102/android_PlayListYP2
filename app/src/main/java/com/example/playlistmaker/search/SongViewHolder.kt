package com.example.playlistmaker.search

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.model.Song
import java.text.SimpleDateFormat
import java.util.Locale

class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private val coverImage: ImageView = itemView.findViewById(R.id.track_image)
    private val titleText: TextView = itemView.findViewById(R.id.track_name)
    private val artistText: TextView = itemView.findViewById(R.id.artist_name)

    fun bind(song: Song) {
        titleText.text = song.title

        val formattedTime = SimpleDateFormat("mm:ss", Locale.getDefault()).format(song.length)
        artistText.text = String.format("%s • %s", song.creator, formattedTime)

        Glide.with(itemView)
            .load(song.image)
            .placeholder(R.drawable.rounded_placeholder)
            .transform(CenterCrop(), RoundedCorners(itemView.resources.getDimensionPixelSize(R.dimen.corner_radius_8)))
            .into(coverImage)
    }
}