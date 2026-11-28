package com.melo.desktop.library

import com.melo.desktop.data.Song
import kotlinx.coroutines.Dispatchers
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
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
                var title = parts.getOrNull(1) ?: parts.getOrNull(0) ?: base
                var artist = parts.getOrNull(0)?.takeIf { parts.size > 1 } ?: "Artista desconocido"
                var album = file.parentFile?.name ?: "Álbum desconocido"
                var durationMs = 0L
                var artworkPath: String? = File(file.parentFile, "cover.jpg")
                    .takeIf { it.exists() }?.absolutePath
                try {
                    val audio = AudioFileIO.read(file)
                    val tag = audio.tag
                    title = tag?.getFirst(FieldKey.TITLE)?.takeIf { it.isNotBlank() } ?: title
                    artist = tag?.getFirst(FieldKey.ARTIST)?.takeIf { it.isNotBlank() } ?: artist
                    album = tag?.getFirst(FieldKey.ALBUM)?.takeIf { it.isNotBlank() } ?: album
                    durationMs = audio.audioHeader?.trackLength?.times(1000L) ?: 0L
                    val embedded = tag?.getFirstArtwork()
                    val bytes = embedded?.binaryData
                    if (bytes != null && bytes.isNotEmpty()) {
                        val cacheDir = File(System.getProperty("user.home"), ".melo/desktop-artwork")
                        cacheDir.mkdirs()
                        val out = File(cacheDir, "${file.canonicalPath.hashCode()}.jpg")
                        if (!out.exists()) out.writeBytes(bytes)
                        artworkPath = out.absolutePath
                    }
                } catch (_: Exception) {
                    // Keep filename-derived metadata for malformed/unsupported files.
                }
                Song(
                    id = file.canonicalPath.hashCode().toString(),
                    path = file.absolutePath,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = durationMs,
                    artworkPath = artworkPath
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            .toList()
    }
}
