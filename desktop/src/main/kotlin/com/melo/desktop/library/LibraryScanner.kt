package com.melo.desktop.library

import com.melo.desktop.data.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Extensions reused from Melo Android StoragePathUtils.DEFAULT_AUDIO_EXTENSIONS. */
private val AUDIO_EXTENSIONS = setOf(
    "mp3", "flac", "wav", "m4a", "aac", "ogg", "oga", "opus", "wma",
    "ape", "alac", "aiff", "aif", "dsd", "dsf", "dff", "mid", "midi"
)

class LibraryScanner {
    suspend fun scan(folders: List<String>): List<Song> = withContext(Dispatchers.IO) {
        folders.asSequence()
            .map(::File)
            .filter { it.exists() && it.isDirectory }
            .flatMap { root ->
                root.walkTopDown()
                    .filter { it.isFile && !it.isHidden && it.extension.lowercase() in AUDIO_EXTENSIONS }
            }
            .distinctBy { it.canonicalPath }
            .map { file ->
                val base = file.nameWithoutExtension
                val parts = base.split(" - ", limit = 2)
                Song(
                    id = file.canonicalPath.hashCode().toString(),
                    path = file.absolutePath,
                    title = parts.getOrNull(1) ?: parts.getOrNull(0) ?: base,
                    artist = parts.getOrNull(0)?.takeIf { parts.size > 1 } ?: "Artista desconocido",
                    album = file.parentFile?.name ?: "Álbum desconocido",
                    artworkPath = File(file.parentFile, "cover.jpg")
                        .takeIf { it.exists() }?.absolutePath
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            .toList()
    }
}
