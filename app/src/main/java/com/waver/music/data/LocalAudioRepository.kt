package com.waver.music.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: Uri,
    val artworkUri: Uri,
    val format: String
)

class LocalAudioRepository(private val context: Context) {

    suspend fun loadLocalTracks(): List<Track> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<Track>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        // Include all music/audio >= 10s so .m4a / lossless tracks aren't dropped
        val selection = "${MediaStore.Audio.Media.DURATION} >= 10000"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val albumId = cursor.getLong(albumIdCol)
                val mime = cursor.getString(mimeCol).orEmpty()
                val displayName = cursor.getString(nameCol).orEmpty()
                val format = detectAudioFormat(displayName, mime)

                tracks.add(
                    Track(
                        id = id,
                        title = cursor.getString(titleCol) ?: displayName.substringBeforeLast('.'),
                        artist = cursor.getString(artistCol) ?: "Unknown Artist",
                        album = cursor.getString(albumCol) ?: "Unknown Album",
                        durationMs = cursor.getLong(durationCol),
                        contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id),
                        artworkUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId),
                        format = format
                    )
                )
            }
        }
        tracks
    }

    private fun detectAudioFormat(fileName: String, mimeType: String): String {
        val ext = fileName.substringAfterLast('.', "").uppercase()
        if (ext in setOf("FLAC", "WAV", "M4A", "MP3", "OPUS", "OGG", "AAC", "ALAC", "AIFF", "DSF", "DFF", "WMA", "APE")) {
            return ext
        }
        return when {
            mimeType.contains("flac", true) -> "FLAC"
            mimeType.contains("wav", true) -> "WAV"
            mimeType.contains("mp4", true) || mimeType.contains("m4a", true) -> "M4A"
            mimeType.contains("mpeg", true) -> "MP3"
            mimeType.contains("opus", true) -> "OPUS"
            mimeType.contains("ogg", true) -> "OGG"
            mimeType.contains("aac", true) -> "AAC"
            else -> "AUDIO"
        }
    }
}