package com.example.playlistmaker.model

import java.io.Serializable

data class Song(
    val uid: Long,
    val title: String,
    val creator: String,
    val length: Long,
    val image: String,
    val albumTitle: String?,
    val year: String?,
    val style: String?,
    val region: String?,
    val streamUrl: String?
) : Serializable {

    fun fetchHighResCover(): String {
        return image.let { url ->
            val delimiter = "/"
            val newSuffix = "512x512bb.jpg"
            url.substringBeforeLast(delimiter) + delimiter + newSuffix
        }
    }
}