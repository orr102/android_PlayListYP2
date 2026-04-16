package com.example.playlistmaker.player

import android.content.Intent
import android.content.res.ColorStateList
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.Group
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.playlist_creator.CreatePlaylistActivity
import com.example.playlistmaker.R
import com.example.playlistmaker.db.AppDatabase
import com.example.playlistmaker.db.PlaylistEntity
import com.example.playlistmaker.db.SongDbConvertor
import com.example.playlistmaker.model.Song
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class PlayerActivity : AppCompatActivity() {

    private enum class PlaybackStatus { IDLE, PREPARED, ACTIVE, PAUSED }

    private var state = PlaybackStatus.IDLE
    private val audioPlayer = MediaPlayer()
    private val uiHandler = Handler(Looper.getMainLooper())
    private val gson = Gson()
    private val mapper = SongDbConvertor()

    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnFavorite: ImageButton
    private lateinit var tvTimer: TextView
    private lateinit var db: AppDatabase
    private var isLiked = false

    private val timeUpdater = object : Runnable {
        override fun run() {
            if (state == PlaybackStatus.ACTIVE) {
                tvTimer.text = formatMs(audioPlayer.currentPosition)
                uiHandler.postDelayed(this, 300L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_screen_player)

        val song = intent.getSerializableExtra("EXTRA_TRACK") as? Song ?: return
        db = AppDatabase.getInstance(this)

        setupViews(song)
        initBottomSheet(song)
        initFavorites(song)
        initAudio(song.streamUrl)
    }

    private fun setupViews(song: Song) {
        findViewById<ImageButton>(R.id.back_button).setOnClickListener { finish() }

        btnPlayPause = findViewById(R.id.play_button)
        btnFavorite = findViewById(R.id.favorite_button)
        tvTimer = findViewById(R.id.playback_time)

        findViewById<TextView>(R.id.track_name).text = song.title
        findViewById<TextView>(R.id.artist_name).text = song.creator
        findViewById<TextView>(R.id.duration_value).text = formatMs(song.length.toInt())
        findViewById<TextView>(R.id.year_value).text = song.year?.take(4).orEmpty()
        findViewById<TextView>(R.id.genre_value).text = song.style
        findViewById<TextView>(R.id.country_value).text = song.region

        if (!song.albumTitle.isNullOrEmpty()) {
            findViewById<TextView>(R.id.album_value).text = song.albumTitle
            findViewById<View>(R.id.album_row).visibility = View.VISIBLE
        } else {
            findViewById<View>(R.id.album_row).visibility = View.GONE
        }

        Glide.with(this)
            .load(song.fetchHighResCover())
            .placeholder(R.drawable.rounded_placeholder)
            .transform(CenterCrop(), RoundedCorners(resources.getDimensionPixelSize(R.dimen.corner_radius_8)))
            .into(findViewById(R.id.cover_image))

        btnPlayPause.setOnClickListener { togglePlayer() }
    }

    private fun initBottomSheet(song: Song) {
        val bottomSheet = findViewById<LinearLayout>(R.id.playlists_bottom_sheet)
        val overlay = findViewById<View>(R.id.overlay)
        val behavior = BottomSheetBehavior.from(bottomSheet).apply {
            state = BottomSheetBehavior.STATE_HIDDEN
        }

        behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                overlay.visibility = if (newState == BottomSheetBehavior.STATE_HIDDEN) View.GONE else View.VISIBLE
            }
            override fun onSlide(bottomSheet: View, slideOffset: Float) {}
        })

        findViewById<ImageButton>(R.id.add_to_playlist_button).setOnClickListener {
            behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }

        findViewById<Button>(R.id.bs_new_playlist_button).setOnClickListener {
            startActivity(Intent(this, CreatePlaylistActivity::class.java))
        }

        val adapter = BottomSheetPlaylistAdapter(emptyList()) { playlist ->
            addTrackToPlaylist(playlist, song, behavior)
        }

        findViewById<RecyclerView>(R.id.bs_recycler_view).apply {
            layoutManager = LinearLayoutManager(this@PlayerActivity)
            this.adapter = adapter
        }

        lifecycleScope.launch {
            db.playlistData().fetchAll().collect { adapter.refresh(it) }
        }
    }

    private fun addTrackToPlaylist(playlist: PlaylistEntity, song: Song, behavior: BottomSheetBehavior<LinearLayout>) {
        val type = object : TypeToken<MutableList<Long>>() {}.type
        val ids: MutableList<Long> = if (playlist.contentIds.isNotBlank() && playlist.contentIds != "[]") {
            gson.fromJson(playlist.contentIds, type)
        } else {
            mutableListOf()
        }

        if (ids.contains(song.uid)) {
            Toast.makeText(this, "Трек уже добавлен в плейлист ${playlist.title}", Toast.LENGTH_SHORT).show()
        } else {
            ids.add(song.uid)
            lifecycleScope.launch {
                db.playlistData().update(playlist.copy(contentIds = gson.toJson(ids), size = ids.size))
                Toast.makeText(this@PlayerActivity, "Добавлено в плейлист ${playlist.title}", Toast.LENGTH_SHORT).show()
                behavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
        }
    }

    private fun initFavorites(song: Song) {
        lifecycleScope.launch {
            db.songData().loadFavoriteIds().collect { ids ->
                isLiked = ids.contains(song.uid)
                updateFavoriteIcon()
            }
        }

        btnFavorite.setOnClickListener {
            lifecycleScope.launch {
                if (isLiked) {
                    db.songData().removeFavorite(mapper.reverse(song))
                } else {
                    db.songData().addFavorite(mapper.reverse(song))
                }
            }
        }
    }

    private fun initAudio(url: String?) {
        if (url.isNullOrEmpty()) return
        audioPlayer.apply {
            setDataSource(url)
            prepareAsync()
            setOnPreparedListener {
                btnPlayPause.isEnabled = true
                state = PlaybackStatus.PREPARED
            }
            setOnCompletionListener {
                state = PlaybackStatus.PREPARED
                btnPlayPause.setImageResource(R.drawable.ic_play)
                uiHandler.removeCallbacks(timeUpdater)
                tvTimer.text = getString(R.string.player_playback_time_default)
            }
        }
    }

    private fun togglePlayer() {
        when (state) {
            PlaybackStatus.ACTIVE -> {
                audioPlayer.pause()
                btnPlayPause.setImageResource(R.drawable.ic_play)
                state = PlaybackStatus.PAUSED
                uiHandler.removeCallbacks(timeUpdater)
            }
            PlaybackStatus.PREPARED, PlaybackStatus.PAUSED -> {
                audioPlayer.start()
                btnPlayPause.setImageResource(R.drawable.ic_pause)
                state = PlaybackStatus.ACTIVE
                uiHandler.post(timeUpdater)
            }
            else -> {}
        }
    }

    private fun updateFavoriteIcon() {
        val color = ContextCompat.getColor(this, if (isLiked) R.color.pink else R.color.icon_tint)
        btnFavorite.imageTintList = ColorStateList.valueOf(color)
    }

    private fun formatMs(ms: Int) = SimpleDateFormat("mm:ss", Locale.getDefault()).format(ms)

    override fun onPause() {
        super.onPause()
        if (state == PlaybackStatus.ACTIVE) togglePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        uiHandler.removeCallbacks(timeUpdater)
        audioPlayer.release()
    }
}