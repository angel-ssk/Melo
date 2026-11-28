package com.melo.desktop.ui.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.melo.desktop.melo_desktop.generated.resources.Res
import com.melo.desktop.melo_desktop.generated.resources.material_symbols_outlined
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

/** Material Symbols ligatures — same font Melo Android uses. */
@Composable
fun MeloIcon(
    name: String,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Text(
        text = name,
        modifier = modifier,
        fontFamily = FontFamily(Font(Res.font.material_symbols_outlined)),
        fontSize = 22.sp,
        color = tint
    )
}

object MeloIconName {
    const val Home = "home"
    const val Library = "library_music"
    const val Songs = "music_note"
    const val Albums = "album"
    const val Artists = "artist"
    const val Playlists = "queue_music"
    const val Folders = "folder"
    const val Liked = "favorite"
    const val Recent = "history"
    const val History = "history"
    const val Stats = "monitoring"
    const val Settings = "settings"
    const val Search = "search"
    const val Play = "play_arrow"
    const val Pause = "pause"
    const val Next = "skip_next"
    const val SkipNext = "skip_next"
    const val Previous = "skip_previous"
    const val SkipPrevious = "skip_previous"
    const val QueueMusic = "queue_music"
    const val Fullscreen = "fullscreen"
    const val ExpandMore = "expand_more"
    const val Shuffle = "shuffle"
    const val Repeat = "repeat"
    const val ChevronLeft = "chevron_left"
    const val ChevronRight = "chevron_right"
    const val Edit = "edit"
    const val Person = "person"
    const val Palette = "palette"
    const val Lyrics = "lyrics"
    const val Info = "info"
}
