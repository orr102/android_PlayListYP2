package com.example.playlistmaker.library

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.playlist_creator.CreatePlaylistActivity
import com.example.playlistmaker.R
import com.example.playlistmaker.db.AppDatabase
import kotlinx.coroutines.launch

class PlaylistsFragment : Fragment() {

    private var gridControl: RecyclerView? = null
    private var noContentBox: LinearLayout? = null
    private var btnAddCollection: Button? = null

    private lateinit var dataAdapter: PlaylistAdapter
    private lateinit var store: AppDatabase

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.layout_playlists, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(view) {
            gridControl = findViewById(R.id.recycler_view)
            noContentBox = findViewById(R.id.empty_state_layout)
            btnAddCollection = findViewById(R.id.new_playlist_button)
        }

        store = AppDatabase.getInstance(requireContext())
        dataAdapter = PlaylistAdapter(emptyList())

        gridControl?.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = dataAdapter
        }

        btnAddCollection?.setOnClickListener {
            startActivity(Intent(requireContext(), CreatePlaylistActivity::class.java))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            store.playlistData().fetchAll().collect { collections ->
                if (collections.isEmpty()) {
                    gridControl?.visibility = View.GONE
                    noContentBox?.visibility = View.VISIBLE
                } else {
                    gridControl?.visibility = View.VISIBLE
                    noContentBox?.visibility = View.GONE
                    dataAdapter.refreshData(collections)
                }
            }
        }
    }

    companion object {
        fun newInstance() = PlaylistsFragment()
    }
}