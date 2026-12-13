package com.composemediafeed.core.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val POSTER_SIZE = 720

internal class AndroidClipStorage(context: Context) : ClipStorage {
    private val directory = File(context.filesDir, "clips")

    override fun newClip(): String {
        directory.mkdirs()
        return "${UUID.randomUUID()}.mp4"
    }

    override fun pathOf(file: String): String = File(directory, file).path

    override fun uriOf(file: String): String = Uri.fromFile(File(directory, file)).toString()

    override suspend fun createPoster(clip: String): String? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(pathOf(clip))
            val frame = retriever.posterFrame() ?: return@withContext null
            val poster = "${clip.substringBeforeLast('.')}.jpg"
            File(directory, poster).outputStream().use { frame.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            poster
        } catch (_: RuntimeException) {
            // MediaMetadataRetriever lanza excepciones genéricas con archivos dañados.
            null
        } finally {
            retriever.release()
        }
    }

    override fun delete(clip: String) {
        File(directory, clip).delete()
    }

    private fun MediaMetadataRetriever.posterFrame(): Bitmap? {
        val option = MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            getScaledFrameAtTime(0, option, POSTER_SIZE, POSTER_SIZE)
        } else {
            getFrameAtTime(0, option)
        }
    }
}
