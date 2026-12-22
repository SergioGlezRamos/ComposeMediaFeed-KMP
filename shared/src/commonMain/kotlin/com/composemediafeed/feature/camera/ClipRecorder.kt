package com.composemediafeed.feature.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

internal const val MAX_CLIP_MILLIS = 60_000L

/** Vista previa y grabación. Su estado es observable desde Compose. */
@Stable
internal interface ClipRecorder {
    val canSwitchCamera: Boolean
    val isUnavailable: Boolean

    /** Duración grabada, o `null` si no se está grabando. */
    val recordedMillis: Long?

    /** Mantiene la cámara abierta hasta que se cancele la corrutina. */
    suspend fun bind(useFront: Boolean)

    /** Graba en [path] hasta [stop] o el límite de duración. [onFinished] indica si el archivo se puede usar. */
    fun start(path: String, onFinished: (usable: Boolean) -> Unit)
    fun stop()
}

@Composable
internal expect fun rememberClipRecorder(): ClipRecorder

@Composable
internal expect fun CameraPreview(recorder: ClipRecorder, modifier: Modifier = Modifier)

internal fun formatDuration(millis: Long): String {
    val seconds = millis / 1_000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
