package com.melo.desktop.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.melo.desktop.audio.AudioEngineFactory
import com.melo.desktop.audio.CrossfadeMixer
import com.melo.desktop.audio.TransitionMode
import com.melo.desktop.audio.TransitionSettings
import com.melo.desktop.data.SettingsStore
import com.melo.desktop.data.Song
import com.melo.desktop.library.LibraryScanner
import com.melo.desktop.lyrics.LrcReader
import com.melo.desktop.ui.components.CollapsibleSidebar
import com.melo.desktop.ui.components.MeloIcon
import com.melo.desktop.ui.components.MeloIconName
import com.melo.desktop.ui.components.SidebarItem
import com.melo.desktop.ui.screens.AlbumsScreen
import com.melo.desktop.ui.screens.ArtistsScreen
import com.melo.desktop.ui.screens.FoldersScreen
import com.melo.desktop.ui.screens.HomeScreen
import com.melo.desktop.ui.screens.LibraryScreen
import com.melo.desktop.ui.screens.SimpleListScreen
import com.melo.desktop.ui.screens.PlaceholderScreen
import com.melo.desktop.ui.screens.PlayerScreen
import com.melo.desktop.ui.screens.QueuePanel
import com.melo.desktop.ui.screens.SettingsHubScreen
import com.melo.desktop.ui.screens.StatsScreen
import kotlinx.coroutines.launch
import java.io.File

private val SidebarItems = listOf(
    SidebarItem("home", "Inicio", MeloIconName.Home),
    SidebarItem("library", "LIBRERÍA", isHeader = true),
    SidebarItem("library", "Biblioteca", MeloIconName.Library),
    SidebarItem("albums", "Álbumes", MeloIconName.Albums),
    SidebarItem("artists", "Artistas", MeloIconName.Artists),
    SidebarItem("playlists", "Playlists", MeloIconName.Playlists),
    SidebarItem("folders", "Carpetas", MeloIconName.Folders),
    SidebarItem("liked", "Favoritos", MeloIconName.Liked),
    SidebarItem("quick", "ACCESO RÁPIDO", isHeader = true),
    SidebarItem("added", "Añadidos recientemente", MeloIconName.Recent),
    SidebarItem("most", "Más escuchados", MeloIconName.Stats),
    SidebarItem("played", "Reproducidos recientemente", MeloIconName.History),
    SidebarItem("stats", "Estadísticas", MeloIconName.Stats),
    SidebarItem("settings", "Ajustes", MeloIconName.Settings)
)

@Composable
fun MeloShell(settingsStore: SettingsStore) {
    val settings by settingsStore.settings.collectAsState()
    var sidebarExpanded by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf("home") }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var playerExpanded by remember { mutableStateOf(false) }
    var queueOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val visibleSongs = remember(searchQuery, songs) {
        if (searchQuery.isBlank()) songs else songs.filter {
            it.title.contains(searchQuery, true) || it.artist.contains(searchQuery, true) ||
                it.album.contains(searchQuery, true)
        }
    }

    val mixer = remember {
        val (a, b) = AudioEngineFactory.createPair()
        CrossfadeMixer(a, b)
    }
    val isPlaying by mixer.current.isPlaying.collectAsState()
    val positionMs by mixer.current.positionMs.collectAsState()
    val lyrics = remember(currentSong?.path) { LrcReader.read(currentSong?.path ?: "") }
    val scope = rememberCoroutineScope()
    val scanner = remember { LibraryScanner() }

    LaunchedEffect(settings.libraryFolders) {
        val folders = settings.libraryFolders.ifEmpty {
            listOf(File(System.getProperty("user.home"), "Music").absolutePath)
                .filter { File(it).exists() }
        }
        songs = scanner.scan(folders)
    }

    fun play(song: Song) {
        currentSong = song
        scope.launch {
            if (settings.crossfade) {
                mixer.crossfadeTo(
                    song.path,
                    TransitionSettings(
                        mode = TransitionMode.OVERLAP,
                        durationMs = settings.crossfadeDurationMs,
                        isManualSkip = true
                    )
                )
            } else {
                mixer.current.load(song.path)
                mixer.current.setVolume(1f)
                mixer.current.play()
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Row {
            CollapsibleSidebar(
                items = SidebarItems,
                selected = selected,
                expanded = sidebarExpanded,
                onSelect = { selected = it },
                onToggle = { sidebarExpanded = !sidebarExpanded }
            )

            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MeloIcon(MeloIconName.ChevronLeft)
                    MeloIcon(MeloIconName.ChevronRight)
                    Spacer(Modifier.width(8.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { androidx.compose.material3.Text("Buscar canciones, álbumes, artistas… (Ctrl+K)") }
                    )
                }

                androidx.compose.foundation.layout.Row(Modifier.weight(1f)) {
                    if (playerExpanded) {
                        PlayerScreen(
                            song = currentSong,
                            isPlaying = isPlaying,
                            settings = settings,
                            lyrics = lyrics,
                            positionMs = positionMs,
                            expanded = true,
                            onExpand = { playerExpanded = false },
                            onToggleQueue = { queueOpen = !queueOpen },
                            queueOpen = queueOpen,
                            onPlayPause = { if (isPlaying) mixer.pause() else mixer.play() },
                            onToggleCrossfade = { settingsStore.update { it.copy(crossfade = !it.crossfade) } }
                        )
                        return@Row
                    }
                    when (selected) {
                        "home" -> HomeScreen(visibleSongs) { play(it) }
                        "library" -> LibraryScreen(visibleSongs) { play(it) }
                        "albums" -> AlbumsScreen(visibleSongs) { play(it) }
                        "artists" -> ArtistsScreen(visibleSongs) { play(it) }
                        "folders" -> FoldersScreen(visibleSongs) { play(it) }
                        "liked" -> SimpleListScreen("Favoritos", emptyList(), "Aún no hay favoritos.") { play(it) }
                        "added" -> SimpleListScreen("Añadidos recientemente", visibleSongs.take(12), "Aún no hay canciones.") { play(it) }
                        "most" -> SimpleListScreen("Más escuchados", emptyList(), "Escucha canciones para ver tus favoritos.") { play(it) }
                        "played" -> SimpleListScreen("Reproducidos recientemente", visibleSongs.take(10), "Aún no hay reproducciones.") { play(it) }
                        "playlists" -> SimpleListScreen("Playlists", emptyList(), "Crea tu primera playlist desde la biblioteca.") { play(it) }
                        "stats" -> StatsScreen()
                        "settings" -> SettingsHubScreen(settings) { settingsStore.update { _ -> it } }
                        else -> PlaceholderScreen(selected.replaceFirstChar { it.uppercase() })
                    }
                }

                if (queueOpen && currentSong != null) {
                    QueuePanel(songs, currentSong) { play(it) }
                }

                // Player stays docked below the content, like Melo Android's mini-player.
                if (currentSong != null && selected != "settings" && !playerExpanded) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(90.dp)) {
                        PlayerScreen(
                            song = currentSong,
                            isPlaying = isPlaying,
                            settings = settings,
                            lyrics = lyrics,
                            positionMs = positionMs,
                            expanded = false,
                            onExpand = { playerExpanded = true },
                            onToggleQueue = { queueOpen = !queueOpen },
                            queueOpen = queueOpen,
                            onPlayPause = {
                                if (isPlaying) mixer.pause() else mixer.play()
                            },
                            onToggleCrossfade = {
                                settingsStore.update { it.copy(crossfade = !it.crossfade) }
                            }
                        )
                    }
                }
            }
        }
    }
}
