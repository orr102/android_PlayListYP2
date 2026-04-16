package com.example.playlistmaker.search

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.player.PlayerActivity
import com.example.playlistmaker.R
import com.example.playlistmaker.model.Song
import com.example.playlistmaker.network.RetrofitClient
import com.example.playlistmaker.network.TrackMapper
import com.example.playlistmaker.network.SearchResponse
import com.example.playlistmaker.ui.SongAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FindTracksActivity : AppCompatActivity() {

    private lateinit var inputField: EditText
    private lateinit var clearIcon: ImageView
    private lateinit var backIcon: ImageButton
    private lateinit var resultList: RecyclerView
    private lateinit var historyList: RecyclerView
    private lateinit var historyContainer: LinearLayout
    private lateinit var clearHistoryBtn: Button
    private lateinit var loader: ProgressBar
    private lateinit var errorLayout: LinearLayout
    private lateinit var emptyLayout: LinearLayout
    private lateinit var retryBtn: Button

    private lateinit var historyStorage: SearchHistory

    private lateinit var adapterResults: SongAdapter
    private lateinit var adapterHistory: SongAdapter

    private var songs: MutableList<Song> = mutableListOf()
    private var lastQuery: String = ""

    private var isClickAllowed = true
    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable { performSearch(inputField.text.toString()) }

    companion object {
        private const val SEARCH_DEBOUNCE = 2000L
        private const val CLICK_DEBOUNCE = 1000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        bindViews()
        setupAdapters()
        setupListeners()
        updateHistoryList()
        showHistoryConditionally(true)
    }

    private fun bindViews() {
        historyStorage = SearchHistory(this)

        inputField = findViewById(R.id.search_field)
        clearIcon = findViewById(R.id.clear_button)
        backIcon = findViewById(R.id.back_button)
        resultList = findViewById(R.id.recycler_view)
        historyContainer = findViewById(R.id.history_block)
        clearHistoryBtn = findViewById(R.id.clear_history_btn)
        historyList = findViewById(R.id.history_recycler)

        loader = findViewById(R.id.progress_bar)
        errorLayout = findViewById(R.id.error_group)
        emptyLayout = findViewById(R.id.empty_result_group)
        retryBtn = findViewById(R.id.refresh_button)
    }

    private fun clickDebounce(): Boolean {
        val allowed = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            handler.postDelayed({ isClickAllowed = true }, CLICK_DEBOUNCE)
        }
        return allowed
    }

    private fun scheduleSearch() {
        handler.removeCallbacks(searchRunnable)
        handler.postDelayed(searchRunnable, SEARCH_DEBOUNCE)
    }

    private fun setupAdapters() {
        adapterResults = SongAdapter(songs) { song ->
            if (clickDebounce()) {
                historyStorage.saveTrack(song)
                updateHistoryList()
                openPlayer(song)
            }
        }
        resultList.layoutManager = LinearLayoutManager(this)
        resultList.adapter = adapterResults

        adapterHistory = SongAdapter(mutableListOf()) { song ->
            if (clickDebounce()) {
                historyStorage.saveTrack(song)
                updateHistoryList()
                openPlayer(song)
            }
        }
        historyList.layoutManager = LinearLayoutManager(this)
        historyList.adapter = adapterHistory
    }

    private fun setupListeners() {
        backIcon.setOnClickListener { finish() }

        clearHistoryBtn.setOnClickListener {
            historyStorage.clear()
            updateHistoryList()
            showHistoryConditionally(true)
        }

        inputField.setOnFocusChangeListener { _, hasFocus ->
            showHistoryConditionally(hasFocus)
        }

        inputField.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString() ?: ""
                clearIcon.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE

                if (text.isEmpty()) {
                    handler.removeCallbacks(searchRunnable)
                    showHistoryView()
                } else {
                    historyContainer.visibility = View.GONE
                    scheduleSearch()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        clearIcon.setOnClickListener {
            inputField.setText("")
            hideKeyboard()
            handler.removeCallbacks(searchRunnable)
            showHistoryView()
        }

        inputField.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                handler.removeCallbacks(searchRunnable)
                performSearch(inputField.text.toString())
                true
            } else false
        }

        retryBtn.setOnClickListener {
            if (lastQuery.isNotEmpty()) performSearch(lastQuery)
        }
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return

        lastQuery = query
        hideKeyboard()
        changeState(UiState.LOADING)

        RetrofitClient.apiService.executeSearch(query).enqueue(object : Callback<SearchResponse> {
            override fun onResponse(call: Call<SearchResponse>, response: Response<SearchResponse>) {
                if (response.isSuccessful) {
                    val tracks = response.body()?.entries?.map { TrackMapper.convert(it) } ?: emptyList()
                    if (tracks.isEmpty()) changeState(UiState.EMPTY)
                    else changeState(UiState.CONTENT, tracks)
                } else {
                    changeState(UiState.ERROR)
                }
            }

            override fun onFailure(call: Call<SearchResponse>, t: Throwable) {
                changeState(UiState.ERROR)
            }
        })
    }

    private fun openPlayer(song: Song) {
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("EXTRA_TRACK", song)
        })
    }

    private enum class UiState { LOADING, CONTENT, EMPTY, ERROR }

    private fun changeState(state: UiState, data: List<Song> = emptyList()) {
        loader.visibility = if (state == UiState.LOADING) View.VISIBLE else View.GONE
        resultList.visibility = if (state == UiState.CONTENT) View.VISIBLE else View.GONE
        errorLayout.visibility = if (state == UiState.ERROR) View.VISIBLE else View.GONE
        emptyLayout.visibility = if (state == UiState.EMPTY) View.VISIBLE else View.GONE
        historyContainer.visibility = View.GONE

        if (state != UiState.LOADING) {
            songs.clear()
            songs.addAll(data)
            adapterResults.notifyDataSetChanged()
        }
    }

    private fun showHistoryView() {
        loader.visibility = View.GONE
        resultList.visibility = View.GONE
        errorLayout.visibility = View.GONE
        emptyLayout.visibility = View.GONE

        historyContainer.visibility = if (historyStorage.getHistory().isNotEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateHistoryList() {
        adapterHistory.updateTracks(historyStorage.getHistory())
    }

    private fun showHistoryConditionally(hasFocus: Boolean) {
        val isInputEmpty = inputField.text.isEmpty()
        val hasData = historyStorage.getHistory().isNotEmpty()
        historyContainer.visibility = if (hasFocus && isInputEmpty && hasData) View.VISIBLE else View.GONE
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(inputField.windowToken, 0)
    }
}