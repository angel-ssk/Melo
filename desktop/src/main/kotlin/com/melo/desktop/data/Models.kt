package com.melo.desktop.data

/** Pure Kotlin domain model — no Uri, no Parcelable. */
data class Song(
    val id: String,
    val path: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long = 0L,
    val trackNumber: Int = 0,
    val year: Int = 0,
    val artworkPath: String? = null
)

data class Playlist(
    val id: String,
    val name: String,
    val songIds: List<String> = emptyList()
)
