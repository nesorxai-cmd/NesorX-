package com.example.data.repository

import com.example.data.local.PlaylistDao
import com.example.data.local.SongDao
import com.example.data.model.Playlist
import com.example.data.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class MusicRepository(
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao
) {
    private val aiService = AIService()

    fun getAllSongs(): Flow<List<Song>> = songDao.getAllSongs()
    
    fun searchSongs(query: String): Flow<List<Song>> = songDao.searchSongs(query)
    
    suspend fun semanticSearchSongs(query: String): List<Song> {
        val allSongs = songDao.getAllSongs().firstOrNull() ?: return emptyList()
        val allTitles = allSongs.map { "${it.title} by ${it.artist}" }
        val matchingTitles = aiService.semanticSearch(query, allTitles)
        
        return allSongs.filter { song ->
            matchingTitles.any { match -> match.contains(song.title, ignoreCase = true) }
        }
    }

    fun getAllPlaylists(): Flow<List<Playlist>> = playlistDao.getAllPlaylists()

    suspend fun populateDummyDataIfNeeded() {
        val currentSongs = songDao.getAllSongs().firstOrNull()
        if (currentSongs.isNullOrEmpty()) {
            val dummySongs = listOf(
                Song("1", "Neon Dreams", "Synthwave Master", "Late Night", "3:45", "https://images.unsplash.com/photo-1614613535308-eb5fbd3d2c17?w=100&h=100&fit=crop"),
                Song("2", "Cosmic Journey", "Stargazer", "Galaxy", "4:12", "https://images.unsplash.com/photo-1493225255756-d9584f8606e9?w=100&h=100&fit=crop"),
                Song("3", "Rainy Day Lo-Fi", "Chill Beats", "Study Time", "2:30", "https://images.unsplash.com/photo-1459749411177-042180ce673c?w=300&h=300&fit=crop")
            )
            songDao.insertSongs(dummySongs)

            val dummyPlaylists = listOf(
                Playlist("p1", "Late Night Focus", "Curated by NesorAI based on your calm mood.", "https://images.unsplash.com/photo-1459749411177-042180ce673c?w=300&h=300&fit=crop", true),
                Playlist("p2", "Workout Mix", "High energy tracks.", "https://images.unsplash.com/photo-1493225255756-d9584f8606e9?w=100&h=100&fit=crop")
            )
            playlistDao.insertPlaylists(dummyPlaylists)
        }
    }
}
