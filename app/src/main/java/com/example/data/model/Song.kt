package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationStr: String,
    val coverUrl: String,
    val isDownloaded: Boolean = false,
    val lyrics: String = ""
)
