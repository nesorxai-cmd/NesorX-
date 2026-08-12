package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DatabaseProvider
import com.example.data.model.Song
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = DatabaseProvider.getDatabase(application)
    private val repository = MusicRepository(database.songDao(), database.playlistDao())

    val songs = repository.getAllSongs()
    val playlists = repository.getAllPlaylists()

    private val _searchResults = MutableStateFlow<List<Song>>(emptyList())
    val searchResults: StateFlow<List<Song>> = _searchResults

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    init {
        viewModelScope.launch {
            repository.populateDummyDataIfNeeded()
        }
    }

    fun performSemanticSearch(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                val results = repository.semanticSearchSongs(query)
                _searchResults.value = results
            } finally {
                _isSearching.value = false
            }
        }
    }
}
