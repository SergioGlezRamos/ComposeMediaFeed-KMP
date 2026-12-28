package com.composemediafeed.feature.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import kotlinx.coroutines.awaitCancellation

internal class CameraXClipRecorder(
    private val context: Context,
    private val owner: LifecycleOwner,
) : ClipRecorder {
    var surfaceRequest by mutableStateOf<SurfaceRequest?>(null)
        private set
    override var canSwitchCamera by mutableStateOf(false)
        private set
    override var isUnavailable by mutableStateOf(false)
        private set
    override var recordedMillis by mutableStateOf<Long?>(null)
        private set

    private val preview = Preview.Builder().build().apply { setSurfaceProvider { surfaceRequest = it } }
    private val videoCapture = VideoCapture.withOutput(
        Recorder.Builder()
            .setQualitySelector(
                QualitySelector.from(Quality.HD, FallbackStrategy.lowerQualityOrHigherThan(Quality.HD)),
            )
            .build(),
    )
    private var recording: Recording? = null

    override suspend fun bind(useFront: Boolean) {
        val provider = ProcessCameraProvider.awaitInstance(context)
        val front = CameraSelector.DEFAULT_FRONT_CAMERA
        val back = CameraSelector.DEFAULT_BACK_CAMERA
        canSwitchCamera = provider.hasCamera(front) && provider.hasCamera(back)
        val selector = listOf(if (useFront) front else back, back, front).firstOrNull(provider::hasCamera)
        if (selector == null) {
            isUnavailable = true
            return
        }
        try {
            provider.bindToLifecycle(owner, selector, preview, videoCapture)
            awaitCancellation()
        } catch (_: IllegalArgumentException) {
            isUnavailable = true
        } finally {
            stop()
            provider.unbind(preview, videoCapture)
        }
    }

    @SuppressLint("MissingPermission") // El audio solo se activa si el permiso está concedido.
    override fun start(path: String, onFinished: (usable: Boolean) -> Unit) {
        if (recording != null) return
        val options = FileOutputOptions.Builder(File(path)).setDurationLimitMillis(MAX_CLIP_MILLIS).build()
        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        recordedMillis = 0
        recording = videoCapture.output.prepareRecording(context, options)
            .apply { if (hasAudio) withAudioEnabled() }
            .start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Status -> recordedMillis = event.recordingStats.recordedDurationNanos / 1_000_000
                    is VideoRecordEvent.Finalize -> {
                        recording = null
                        recordedMillis = null
                        val reachedLimit = event.error == VideoRecordEvent.Finalize.ERROR_DURATION_LIMIT_REACHED
                        onFinished(!event.hasError() || reachedLimit)
                    }
                }
            }
    }

    override fun stop() {
        recording?.stop()
    }
}

@Composable
internal actual fun rememberClipRecorder(): ClipRecorder {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    return remember(owner) { CameraXClipRecorder(context, owner) }
}

@Composable
internal actual fun CameraPreview(recorder: ClipRecorder, modifier: Modifier) {
    (recorder as CameraXClipRecorder).surfaceRequest?.let { CameraXViewfinder(it, modifier) }
}
