package com.example.playlistmaker.library

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.db.PlaylistEntity
import java.io.File

class PlaylistAdapter(
    private var data: List<PlaylistEntity>
) : RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder>() {

    fun refreshData(items: List<PlaylistEntity>) {
        this.data = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = PlaylistViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.view_holder_playlist, parent, false)
    )

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        holder.bind(data[position])
    }

    override fun getItemCount() = data.size

    class PlaylistViewHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val ivCover: ImageView = root.findViewById(R.id.playlist_cover)
        private val tvTitle: TextView = root.findViewById(R.id.playlist_name)
        private val tvAmount: TextView = root.findViewById(R.id.playlist_track_count)

        fun bind(item: PlaylistEntity) = with(item) {
            tvTitle.text = title

            val suffix = when {
                size % 100 in 11..14 -> "треков"
                size % 10 == 1 -> "трек"
                size % 10 in 2..4 -> "трека"
                else -> "треков"
            }
            tvAmount.text = "$size $suffix"

            val radius = itemView.resources.getDimensionPixelSize(R.dimen.corner_radius_8)

            Glide.with(itemView)
                .load(imageLocation?.let { File(it) } ?: R.drawable.ic_placeholder_empty)
                .transform(CenterCrop(), RoundedCorners(radius))
                .into(ivCover)
        }
    }
}