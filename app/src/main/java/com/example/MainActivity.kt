package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.ui.screens.MainViewModel
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      NesorXTheme {
        NesorXApp()
      }
    }
  }
}

@Composable
fun NesorXApp() {
    var selectedTab by remember { mutableStateOf(0) }
    val viewModel: MainViewModel = viewModel()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = BgDark,
                contentColor = Zinc400
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Zinc400,
                        unselectedTextColor = Zinc400
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Zinc400,
                        unselectedTextColor = Zinc400
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Library") },
                    label = { Text("Library") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Zinc400,
                        unselectedTextColor = Zinc400
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Activate AI Agent Voice */ },
                containerColor = Cyan500,
                contentColor = Color.Black
            ) {
                Icon(Icons.Default.Mic, contentDescription = "AI DJ")
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(viewModel, Modifier.padding(innerPadding))
            1 -> SearchScreen(viewModel, Modifier.padding(innerPadding))
            2 -> LibraryScreen(viewModel, Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun HomeScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    val songs by viewModel.songs.collectAsState(initial = emptyList())
    
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Good Evening", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Zinc100)
        }
        
        items(playlists) { playlist ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Zinc800),
                modifier = Modifier.fillMaxWidth().height(80.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = playlist.coverUrl,
                        contentDescription = "Cover",
                        modifier = Modifier.size(80.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(playlist.name, color = Zinc100, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Trending Songs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Zinc100)
        }
        
        items(songs) { song ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = song.coverUrl,
                    contentDescription = "Song Cover",
                    modifier = Modifier.size(56.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, color = Zinc100, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(song.artist, color = Zinc400, fontSize = 14.sp)
                }
                Text(song.durationStr, color = Zinc400, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun SearchScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by mood, lyrics, or title") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Zinc100,
                unfocusedTextColor = Zinc100,
                focusedBorderColor = Cyan500,
                unfocusedBorderColor = Zinc500
            ),
            trailingIcon = {
                IconButton(onClick = { viewModel.performSemanticSearch(query) }) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Cyan500)
                }
            }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (isSearching) {
            CircularProgressIndicator(color = Cyan500, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(searchResults) { song ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = song.coverUrl,
                            contentDescription = "Song Cover",
                            modifier = Modifier.size(56.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, color = Zinc100, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(song.artist, color = Zinc400, fontSize = 14.sp)
                        }
                        Text(song.durationStr, color = Zinc400, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Your Library", color = Zinc100)
    }
}
