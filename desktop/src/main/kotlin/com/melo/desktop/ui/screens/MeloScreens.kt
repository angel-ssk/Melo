package com.melo.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.melo.desktop.ui.theme.MeloWaveAccent
import com.melo.desktop.audio.TransitionSettings
import com.melo.desktop.data.MeloSettingsData
import com.melo.desktop.data.Song
import com.melo.desktop.lyrics.LyricLine
import com.melo.desktop.lyrics.LrcReader
import com.melo.desktop.ui.components.ArtworkImage
import com.melo.desktop.ui.components.MeloIcon
import com.melo.desktop.ui.components.MeloIconName
import com.melo.desktop.ui.theme.SquircleShape

@Composable
fun HomeScreen(songs: List<Song>, onPlay: (Song) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Tu Mix", style = MaterialTheme.typography.displayLarge)
                Text("La mezcla de hoy para ti", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                modifier = Modifier.size(72.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primaryContainer,
                onClick = { songs.firstOrNull()?.let(onPlay) }
            ) {
                Box(contentAlignment = Alignment.Center) { MeloIcon(MeloIconName.Shuffle) }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val collage = songs.take(5)
            collage.forEachIndexed { index, song ->
                Box(modifier = Modifier.padding(horizontal = 6.dp).offset(y = if (index % 2 == 0) 0.dp else 18.dp)) {
                    ArtworkImage(song.artworkPath, 90.dp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(MeloWaveAccent, MaterialTheme.colorScheme.primaryContainer)
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Text("DAILY MELO", style = MaterialTheme.typography.headlineMedium)
                Text("Basado en tu biblioteca local", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                songs.take(4).forEach { song ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onPlay(song) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtworkImage(song.artworkPath, 34.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(song.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(song.artist, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text("Reproducido recientemente", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            songs.take(6).forEach { song ->
                Column(
                    modifier = Modifier.clickable { onPlay(song) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ArtworkImage(song.artworkPath, 92.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(song.title, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(songs: List<Song>, onPlay: (Song) -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Biblioteca", style = MaterialTheme.typography.displaySmall)
        Text("${songs.size} canciones locales", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(songs) { song -> SongRow(song, onPlay) }
        }
    }
}

@Composable
private fun SongRow(song: Song, onPlay: (Song) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable { onPlay(song) }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArtworkImage(song.artworkPath)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleMedium)
            Text(song.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        MeloIcon(MeloIconName.Play)
    }
}

@Composable
private fun WaveLine(progress: Float) {
    val lineColor = MaterialTheme.colorScheme.primary
    val strokeWidth = with(androidx.compose.ui.platform.LocalDensity.current) { 3.dp.toPx() }
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(20.dp)) {
        val p = progress.coerceIn(0f, 1f)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, size.height / 2f)
            var x = 0f
            var i = 0
            while (x < size.width) {
                val active = x / size.width <= p
                val y = size.height / 2f + kotlin.math.sin(i * 0.9f) * (if (active) 5f else 2f)
                lineTo(x, y)
                x += 8f
                i++
            }
        }
        drawPath(
            path,
            lineColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun PlayerScreen(
    song: Song?,
    isPlaying: Boolean,
    settings: MeloSettingsData,
    lyrics: List<LyricLine>,
    positionMs: Long,
    expanded: Boolean = false,
    onExpand: () -> Unit = {},
    onToggleQueue: () -> Unit = {},
    queueOpen: Boolean = false,
    onPlayPause: () -> Unit,
    onToggleCrossfade: () -> Unit
) {
    if (song == null) {
        Column(Modifier.fillMaxSize().padding(28.dp)) {
            Text("Elige una canción en Inicio o Biblioteca.")
        }
        return
    }
    val progress = positionMs.toFloat() / song.durationMs.coerceAtLeast(1).toFloat()

    if (!expanded) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(74.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(22.dp),
            onClick = onExpand
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                ArtworkImage(song.artworkPath, 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(song.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
                MeloIcon(if (isPlaying) MeloIconName.Pause else MeloIconName.Play,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onPlayPause() })
                Spacer(Modifier.width(12.dp))
                MeloIcon(MeloIconName.QueueMusic, modifier = Modifier.clickable(onClick = onToggleQueue))
                Spacer(Modifier.width(10.dp))
                MeloIcon(MeloIconName.Fullscreen)
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MeloIcon(MeloIconName.ExpandMore, modifier = Modifier.clickable(onClick = onExpand))
            Spacer(Modifier.width(10.dp))
            Text("Now Playing", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(24.dp))
        ArtworkImage(song.artworkPath, 200.dp)
        Spacer(Modifier.height(18.dp))
        Text(song.title, style = MaterialTheme.typography.headlineSmall)
        Text(song.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        WaveLine(progress)
        Row(verticalAlignment = Alignment.CenterVertically) {
            MeloIcon(MeloIconName.Shuffle)
            Spacer(Modifier.width(18.dp))
            MeloIcon(MeloIconName.SkipPrevious, modifier = Modifier.clickable {})
            Spacer(Modifier.width(18.dp))
            Surface(
                modifier = Modifier.size(64.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                onClick = onPlayPause
            ) {
                Box(contentAlignment = Alignment.Center) {
                    MeloIcon(if (isPlaying) MeloIconName.Pause else MeloIconName.Play, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Spacer(Modifier.width(18.dp))
            MeloIcon(MeloIconName.SkipNext, modifier = Modifier.clickable {})
            Spacer(Modifier.width(18.dp))
            MeloIcon(MeloIconName.Repeat)
        }
        Spacer(Modifier.height(20.dp))
        val idx = LrcReader.activeIndex(lyrics, positionMs)
        if (idx >= 0) Text(lyrics[idx].text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = settings.crossfade, onCheckedChange = { onToggleCrossfade() })
            Spacer(Modifier.width(10.dp))
            Text("Crossfade")
        }
    }
}

@Composable
fun SettingsScreen(settings: MeloSettingsData, onUpdate: (MeloSettingsData) -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Ajustes", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = settings.basicMode, onCheckedChange = { onUpdate(settings.copy(basicMode = it)) })
            Spacer(Modifier.width(10.dp))
            Text("Experiencia ligera (Modo básico)")
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = settings.crossfade, onCheckedChange = { onUpdate(settings.copy(crossfade = it)) })
            Spacer(Modifier.width(10.dp))
            Text("Crossfade")
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = settings.crossfadeOnSkip, onCheckedChange = { onUpdate(settings.copy(crossfadeOnSkip = it)) })
            Spacer(Modifier.width(10.dp))
            Text("Crossfade al saltar")
        }
        Spacer(Modifier.height(12.dp))
        Text("Duración: ${settings.crossfadeDurationMs} ms", style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(28.dp))
        Text("Tamaño de la interfaz", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Compacto" to 0.85f, "Normal" to 1f, "Grande" to 1.15f).forEach { (label, value) ->
                Button(
                    onClick = { onUpdate(settings.copy(uiScale = value)) },
                    enabled = settings.uiScale != value
                ) { Text(label) }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text("Carpetas de biblioteca", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        var folderPath by remember { mutableStateOf("") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = folderPath,
                onValueChange = { folderPath = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Ruta a tu música") }
            )
            Spacer(Modifier.width(10.dp))
            Button(onClick = {
                if (folderPath.isNotBlank()) {
                    val path = folderPath.trim()
                    onUpdate(settings.copy(libraryFolders = (settings.libraryFolders + path).distinct()))
                    folderPath = ""
                }
            }) { Text("Añadir") }
        }
        settings.libraryFolders.forEach { folder ->
            Text(folder, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatsScreen() {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Estadísticas", style = MaterialTheme.typography.displaySmall)
        Text("Próximamente: tiempo de escucha y tendencias locales.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AlbumsScreen(songs: List<Song>, onPlay: (Song) -> Unit) {
    val albums = songs.groupBy { it.album }
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(999.dp),
                onClick = { songs.firstOrNull()?.let(onPlay) }
            ) { Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) { MeloIcon(MeloIconName.Shuffle); Spacer(Modifier.width(8.dp)); Text("Shuffle") } }
            Spacer(Modifier.width(12.dp))
            Text("${albums.size} álbumes", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            albums.keys.sorted().forEach { album ->
                val list = albums[album].orEmpty()
                val first = list.firstOrNull() ?: return@forEach
                Box(
                    Modifier
                        .size(178.dp, 226.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable { onPlay(first) }
                ) {
                    ArtworkImage(
                        first.artworkPath,
                        178.dp,
                        modifier = Modifier.blur(18.dp)
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            )
                        )
                    )
                    Column(
                        Modifier.align(Alignment.BottomStart).padding(14.dp)
                    ) {
                        Text(album, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(first.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Text("${list.size} canción", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun ArtistsScreen(songs: List<Song>, onPlay: (Song) -> Unit) {
    val artists = songs.groupBy { it.artist }
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Artistas", style = MaterialTheme.typography.displaySmall)
        Text("${artists.size} artistas", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(artists.keys.sorted()) { artist ->
                val first = artists[artist]?.firstOrNull() ?: return@items
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable { onPlay(first) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtworkImage(first.artworkPath, 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(artist, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun FoldersScreen(songs: List<Song>, onPlay: (Song) -> Unit) {
    val folders = songs.mapNotNull { song ->
        song.path.substringBeforeLast('\\', "").takeIf { it.isNotBlank() }
    }.distinct().sorted()
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Carpetas", style = MaterialTheme.typography.displaySmall)
        Text("${folders.size} carpetas con música", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(folders) { folder ->
                val first = songs.first { it.path.startsWith(folder) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable { onPlay(first) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MeloIcon(MeloIconName.Folders, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(folder, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SimpleListScreen(title: String, songs: List<Song>, emptyMessage: String, onPlay: (Song) -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text(title, style = MaterialTheme.typography.displaySmall)
        if (songs.isEmpty()) {
            Text(emptyMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Spacer(Modifier.height(20.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(songs) { song -> SongRow(song, onPlay) }
            }
        }
    }
}

data class SettingsCategory(val id: String, val title: String, val desc: String, val icon: String, val tint: androidx.compose.ui.graphics.Color)

@Composable
fun SettingsHubScreen(settings: MeloSettingsData, onUpdate: (MeloSettingsData) -> Unit) {
    var expanded by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    val categories = listOf(
        SettingsCategory("appearance", "Aspecto y sensación", "Tema, tamaño y Modo básico", MeloIconName.Palette, colors.primaryContainer),
        SettingsCategory("playback", "Reproducción", "Crossfade, saltos y volumen", MeloIconName.Songs, colors.tertiaryContainer),
        SettingsCategory("library", "Biblioteca", "Carpetas y escaneo local", MeloIconName.Folders, colors.secondaryContainer),
        SettingsCategory("lyrics", "Letras", "Visor y sincronización", MeloIconName.Lyrics, colors.surfaceContainerHighest),
        SettingsCategory("about", "Acerca de", "Versión y créditos", MeloIconName.Info, colors.surfaceContainerHigh)
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp)
    ) {
        Text("Ajustes", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(18.dp))
        categories.forEach { cat ->
            val open = expanded == cat.id
            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(22.dp),
                onClick = { expanded = if (open) null else cat.id }
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.size(42.dp).clip(CircleShape), color = cat.tint) {
                        Box(contentAlignment = Alignment.Center) { MeloIcon(cat.icon) }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cat.title, style = MaterialTheme.typography.titleMedium)
                        Text(cat.desc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    MeloIcon(if (open) MeloIconName.ChevronLeft else MeloIconName.ChevronRight)
                }
            }
            androidx.compose.animation.AnimatedVisibility(visible = open) {
                Surface(
                    Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (cat.id) {
                            "appearance" -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = settings.basicMode, onCheckedChange = { onUpdate(settings.copy(basicMode = it)) })
                                    Spacer(Modifier.width(10.dp))
                                    Text("Experiencia ligera")
                                }
                                Text("Tamaño de la interfaz", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Compacto" to 0.85f, "Normal" to 1f, "Grande" to 1.15f).forEach { (label, value) ->
                                        Button(onClick = { onUpdate(settings.copy(uiScale = value)) }, enabled = settings.uiScale != value) { Text(label) }
                                    }
                                }
                            }
                            "playback" -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = settings.crossfade, onCheckedChange = { onUpdate(settings.copy(crossfade = it)) })
                                    Spacer(Modifier.width(10.dp)); Text("Crossfade")
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(checked = settings.crossfadeOnSkip, onCheckedChange = { onUpdate(settings.copy(crossfadeOnSkip = it)) })
                                    Spacer(Modifier.width(10.dp)); Text("Crossfade al saltar")
                                }
                                Text("Duración: ${settings.crossfadeDurationMs} ms")
                            }
                            "library" -> {
                                var folderPath by remember { mutableStateOf("") }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextField(value = folderPath, onValueChange = { folderPath = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Ruta a tu música") })
                                    Spacer(Modifier.width(10.dp))
                                    Button(onClick = { if (folderPath.isNotBlank()) { onUpdate(settings.copy(libraryFolders = (settings.libraryFolders + folderPath.trim()).distinct())); folderPath = "" } }) { Text("Añadir") }
                                }
                                settings.libraryFolders.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                            }
                            "lyrics" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = settings.showLyrics, onCheckedChange = { onUpdate(settings.copy(showLyrics = it)) })
                                Spacer(Modifier.width(10.dp)); Text("Mostrar letras")
                            }
                            "about" -> {
                                Text("Melo Desktop 0.1.0", style = MaterialTheme.typography.titleSmall)
                                Text("Reproductor local · GPL-3.0-or-later · Tipografía Nunito")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QueuePanel(songs: List<Song>, current: Song?, onPlay: (Song) -> Unit) {
    Surface(
        Modifier.fillMaxWidth().height(260.dp).padding(horizontal = 6.dp, vertical = 6.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MeloIcon(MeloIconName.QueueMusic, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text("Next Up", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Text("${songs.size} canciones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(songs) { song ->
                    val active = song.id == current?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable { onPlay(song) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtworkImage(song.artworkPath, 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            Text(song.artist, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text(title, style = MaterialTheme.typography.displaySmall)
        Text("Espacio reservado para la función de Melo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
