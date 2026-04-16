package com.example.playlistmaker.playlist_creator

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.db.AppDatabase
import com.example.playlistmaker.db.PlaylistEntity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class CreatePlaylistActivity : AppCompatActivity() {

    private lateinit var ivPlaylistArt: ImageView
    private lateinit var etNameInput: TextInputEditText
    private lateinit var etDescInput: TextInputEditText
    private lateinit var btnCommitPlaylist: Button
    private lateinit var btnExit: ImageButton

    private var currentArtUri: Uri? = null
    private lateinit var appDb: AppDatabase

    private val artPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            currentArtUri = it
            Glide.with(this)
                .load(it)
                .transform(
                    CenterCrop(),
                    RoundedCorners(resources.getDimensionPixelSize(R.dimen.corner_radius_8))
                )
                .into(ivPlaylistArt)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_playlist)

        appDb = AppDatabase.getInstance(this)

        ivPlaylistArt = findViewById(R.id.playlist_cover)
        etNameInput = findViewById(R.id.name_edit_text)
        etDescInput = findViewById(R.id.description_edit_text)
        btnCommitPlaylist = findViewById(R.id.create_button)
        btnExit = findViewById(R.id.back_button)

        bindActions()
        handleDeviceBackPress()
    }

    private fun bindActions() {
        ivPlaylistArt.setOnClickListener {
            artPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        etNameInput.doOnTextChanged { text, _, _, _ ->
            val isInputValid = !text.isNullOrBlank()
            btnCommitPlaylist.isEnabled = isInputValid

            val activeColor = getColor(R.color.accent)
            val idleColor = getColor(R.color.light_gray)
            btnCommitPlaylist.setBackgroundColor(if (isInputValid) activeColor else idleColor)
        }

        btnCommitPlaylist.setOnClickListener {
            val title = etNameInput.text.toString().trim()
            val info = etDescInput.text.toString().trim()
            val artPath = currentArtUri?.let { persistArtToStorage(it) }

            val newPlaylist = PlaylistEntity(
                title = title,
                note = info,
                imageLocation = artPath,
                contentIds = "[]",
                size = 0
            )

            lifecycleScope.launch {
                appDb.playlistData().save(newPlaylist)
                Toast.makeText(this@CreatePlaylistActivity, "Плейлист $title создан", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnExit.setOnClickListener {
            performSafeExit()
        }
    }

    private fun handleDeviceBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performSafeExit()
            }
        })
    }

    private fun performSafeExit() {
        val namePresent = etNameInput.text?.isNotEmpty() == true
        val descPresent = etDescInput.text?.isNotEmpty() == true
        val artPresent = currentArtUri != null

        if (namePresent || descPresent || artPresent) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Завершить создание плейлиста?")
                .setMessage("Все несохраненные данные будут потеряны")
                .setNeutralButton("Отмена") { dialog, _ ->
                    dialog.dismiss()
                }
                .setPositiveButton("Завершить") { _, _ ->
                    finish()
                }
                .show()
        } else {
            finish()
        }
    }

    private fun persistArtToStorage(uri: Uri): String {
        val dir = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "playlist_covers")
        if (!dir.exists()) dir.mkdirs()

        val targetFile = File(dir, "art_${System.currentTimeMillis()}.jpg")

        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                BitmapFactory.decodeStream(input)?.also { bitmap ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 30, output)
                }
            }
        }

        return targetFile.absolutePath
    }
}