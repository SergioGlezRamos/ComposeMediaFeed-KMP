package com.composemediafeed.core.data

import kotlin.coroutines.resume
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.AVAssetImageGenerator
import platform.AVFoundation.AVURLAsset
import platform.CoreGraphics.CGSizeMake
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.writeToFile
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation

@OptIn(ExperimentalForeignApi::class)
internal class IosClipStorage(private val directory: String) : ClipStorage {
    private val files get() = NSFileManager.defaultManager

    override fun newClip(): String {
        files.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        return "${Uuid.random()}.mov"
    }

    override fun pathOf(file: String): String = "$directory/$file"

    override fun uriOf(file: String): String = NSURL.fileURLWithPath(pathOf(file)).absoluteString.orEmpty()

    override suspend fun createPoster(clip: String): String? {
        val asset = AVURLAsset(uRL = NSURL.fileURLWithPath(pathOf(clip)), options = null)
        val generator = AVAssetImageGenerator(asset = asset).apply {
            appliesPreferredTrackTransform = true
            maximumSize = CGSizeMake(720.0, 1280.0)
        }
        val poster = "${clip.substringBeforeLast('.')}.jpg"
        val isSaved = suspendCancellableCoroutine { continuation ->
            generator.generateCGImageAsynchronouslyForTime(CMTimeMake(value = 0, timescale = 600)) { image, _, _ ->
                // La imagen solo es válida dentro de este bloque, así que se guarda aquí mismo.
                val data = image?.let { UIImageJPEGRepresentation(UIImage(cGImage = it), 0.85) }
                continuation.resume(data?.writeToFile(pathOf(poster), atomically = true) == true)
            }
        }
        return poster.takeIf { isSaved }
    }

    override fun delete(clip: String) {
        files.removeItemAtPath(pathOf(clip), error = null)
    }
}
