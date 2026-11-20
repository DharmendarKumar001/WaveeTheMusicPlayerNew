package com.dharmendar.waveethemusicplayer.data.source

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toUri
import com.dharmendar.waveethemusicplayer.data.mapper.toMediaStoreOrder
import com.dharmendar.waveethemusicplayer.data.source.model.MediaStoreAudio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class MediaStoreDataSource @Inject constructor(@ApplicationContext private val context: Context) {

    fun queryMediaStore(sortOrder: SortOrder = SortOrder.TITLE_ASC): List<MediaStoreAudio> {
        val audios = mutableListOf<MediaStoreAudio>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ID
        )

//        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
//        val sortOrder = "${MediaStore.Audio.Media.DISPLAY_NAME} ACS"
//        val sortOrder = "${MediaStore.Audio.Media.DISPLAY_NAME} DESC"
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder.toMediaStoreOrder()
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val albumNameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol) ?: "Untitled"
                val albumName = cursor.getString(albumNameCol) ?: "Unknown Album"
                val duration = cursor.getLong(durationCol)
                val size = cursor.getLong(sizeCol)
                val dateAdded = cursor.getLong(dateAddedCol)
                val mime = cursor.getString(mimeCol)
                val artist = cursor.getString(artistCol) ?: "Unknown Artist"
                val albumId = cursor.getLong(albumIdCol)

                val contentUri = ContentUris.withAppendedId(collection, id)
                val artworkUri = ContentUris.withAppendedId(
                    "content://media/external/audio/albumart".toUri(),
                    albumId
                )

                audios += MediaStoreAudio(
                    id = id,
                    title = title,
                    albumName = albumName,
                    album = albumId,
                    uri = contentUri,
                    duration = duration,
                    size = size,
                    dateAdded = dateAdded,
                    mimeType = mime,
                    artist = artist,
                    thumbnail = artworkUri
                )
            }
        }
        return audios
    }
}
