package com.composemediafeed.feature.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import platform.AVFoundation.AVAuthorizationStatus
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeAudio
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
internal actual fun rememberCameraPermission(): CameraPermission = remember { IosCameraPermission() }

private class IosCameraPermission : CameraPermission {
    // Si cambia en los ajustes, iOS reinicia la app: no hace falta volver a leerlo al regresar.
    private var status: AVAuthorizationStatus by mutableStateOf(currentStatus())

    override val isGranted: Boolean get() = status == AVAuthorizationStatusAuthorized
    override val isDenied: Boolean get() = !isGranted && status != AVAuthorizationStatusNotDetermined

    override fun request() {
        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
            if (granted) {
                AVCaptureDevice.requestAccessForMediaType(AVMediaTypeAudio) { refresh() }
            } else {
                refresh()
            }
        }
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    // Las respuestas del sistema llegan en un hilo cualquiera.
    private fun refresh() = dispatch_async(dispatch_get_main_queue()) { status = currentStatus() }

    private fun currentStatus() = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
}
