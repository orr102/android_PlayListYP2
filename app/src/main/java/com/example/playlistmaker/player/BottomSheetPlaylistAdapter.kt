package com.example.playlistmaker.player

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

class BottomSheetPlaylistAdapter(
    private var collectionList: List<PlaylistEntity>,
    private val onSelect: (PlaylistEntity) -> Unit
) : RecyclerView.Adapter<BottomSheetPlaylistAdapter.ArtHolder>() {

    fun refresh(newItems: List<PlaylistEntity>) {
        collectionList = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ArtHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.view_holder_bottom_sheet, parent, false)
    )

    override fun onBindViewHolder(holder: ArtHolder, position: Int) {
        val item = collectionList[position]
        holder.render(item)
        holder.itemView.setOnClickListener { onSelect(item) }
    }

    override fun getItemCount() = collectionList.size

    class ArtHolder(root: View) : RecyclerView.ViewHolder(root) {
        private val ivArt = root.findViewById<ImageView>(R.id.bs_playlist_cover)
        private val tvLabel = root.findViewById<TextView>(R.id.bs_playlist_name)
        private val tvCounter = root.findViewById<TextView>(R.id.bs_playlist_track_count)

        fun render(data: PlaylistEntity) = with(data) {
            tvLabel.text = title

            val suffix = when {
                size % 100 in 11..14 -> "треков"
                size % 10 == 1 -> "трек"
                size % 10 in 2..4 -> "трека"
                else -> "треков"
            }
            tvCounter.text = "$size $suffix"

            val cornerPx = itemView.resources.getDimensionPixelSize(R.dimen.corner_radius_8)

            Glide.with(itemView)
                .load(imageLocation?.let { File(it) } ?: R.drawable.ic_placeholder_empty)
                .transform(CenterCrop(), RoundedCorners(cornerPx))
                .into(ivArt)
        }
    }
}