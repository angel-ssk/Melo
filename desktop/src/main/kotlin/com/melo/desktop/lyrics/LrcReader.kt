package com.melo.desktop.lyrics

import java.io.File

data class LyricLine(val timeMs: Long, val text: String)

/** Minimal local LRC reader — word-by-word providers will be added later. */
object LrcReader {
    private val lineRegex = Regex("""^\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?\](.*)$""")

    fun read(songPath: String): List<LyricLine> {
        val file = File(songPath)
        val base = file.nameWithoutExtension
        val candidates = listOf(
            File(file.parentFile, "$base.lrc"),
            File(file.parentFile, " lyrics.lrc"),
            File(file.parentFile, "lyrics.lrc")
        )
        val lrc = candidates.firstOrNull { it.exists() } ?: return emptyList()

        return lrc.readLines().mapNotNull { raw ->
            val m = lineRegex.matchEntire(raw.trim()) ?: return@mapNotNull null
            val minutes = m.groupValues[1].toLong()
            val seconds = m.groupValues[2].toLong()
            val fraction = m.groupValues[3]
            val millis = when {
                fraction.isEmpty() -> 0L
                fraction.length == 2 -> fraction.toLong() * 10L
                else -> fraction.toLong().let { if (it < 100L) it * 10L else it }
            }
            val text = m.groupValues[4].trim()
            LyricLine(minutes * 60_000L + seconds * 1000L + millis, text)
        }.sortedBy { it.timeMs }
    }

    fun activeIndex(lines: List<LyricLine>, positionMs: Long): Int =
        lines.indexOfLast { it.timeMs <= positionMs }
}
