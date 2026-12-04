package fr.spotifeur.data

import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads real MediaStore insertion dates; alphabetical source order is never called Recently Added. */
suspend fun recentLocalMusic(context: Context, tracks: List<Music>): List<Music> = withContext(Dispatchers.IO) {
    if (tracks.isEmpty()) return@withContext emptyList()
    val byId = tracks.associateBy(Music::id)
    val result = mutableListOf<Music>()
    try {
        context.contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Media._ID), "${MediaStore.Audio.Media.IS_MUSIC} != 0", null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC")?.use { cursor ->
            while (cursor.moveToNext() && result.size < 12) {
                byId[LOCAL_TRACK_PREFIX + cursor.getLong(0)]?.let(result::add)
            }
        }
    } catch (_: SecurityException) { /* Permission may have been revoked during the read. */ }
    result
}
