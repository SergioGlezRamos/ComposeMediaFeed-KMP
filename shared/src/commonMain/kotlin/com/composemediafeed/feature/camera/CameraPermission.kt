package com.composemediafeed.feature.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

@Stable
internal interface CameraPermission {
    val isGranted: Boolean

    /** El sistema ya no vuelve a preguntar o la persona lo ha rechazado: solo queda ir a los ajustes. */
    val isDenied: Boolean

    /** Pide la cámara y el micrófono. El micrófono es opcional. */
    fun request()
    fun openSettings()
}

@Composable
internal expect fun rememberCameraPermission(): CameraPermission
