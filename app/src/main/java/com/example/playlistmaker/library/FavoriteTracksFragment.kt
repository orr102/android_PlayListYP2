package com.example.playlistmaker.library

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.R
import com.example.playlistmaker.db.AppDatabase
import com.example.playlistmaker.db.SongDbConvertor
import com.example.playlistmaker.player.PlayerActivity
import com.example.playlistmaker.ui.SongAdapter
import kotlinx.coroutines.launch

class FavoriteTracksFragment : Fragment() {

    private var listDisplay: RecyclerView? = null
    private var stubView: LinearLayout? = null
    private lateinit var dataAdapter: SongAdapter

    private lateinit var store: AppDatabase
    private val mapper = SongDbConvertor()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.layout_favorites, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        store = AppDatabase.getInstance(requireContext())

        view.apply {
            listDisplay = findViewById(R.id.recycler_view)
            stubView = findViewById(R.id.empty_state_layout)
        }

        dataAdapter = SongAdapter(mutableListOf()) { item ->
            startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra("EXTRA_TRACK", item)
            })
        }

        listDisplay?.layoutManager = LinearLayoutManager(requireContext())
        listDisplay?.adapter = dataAdapter

        lifecycleScope.launch {
            store.songData().loadFavorites().collect { entities ->
                val songList = entities.map { mapper.transform(it) }

                when (songList.isEmpty()) {
                    true -> {
                        listDisplay?.visibility = View.GONE
                        stubView?.visibility = View.VISIBLE
                    }
                    false -> {
                        listDisplay?.visibility = View.VISIBLE
                        stubView?.visibility = View.GONE
                        dataAdapter.updateTracks(songList)
                    }
                }
            }
        }
    }

    companion object {
        fun newInstance() = FavoriteTracksFragment()
    }
}