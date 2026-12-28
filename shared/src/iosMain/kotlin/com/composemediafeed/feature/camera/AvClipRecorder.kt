package com.composemediafeed.feature.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureDevicePosition
import platform.AVFoundation.AVCaptureDevicePositionBack
import platform.AVFoundation.AVCaptureDevicePositionFront
import platform.AVFoundation.AVCaptureDeviceTypeBuiltInWideAngleCamera
import platform.AVFoundation.AVCaptureFileOutput
import platform.AVFoundation.AVCaptureFileOutputRecordingDelegateProtocol
import platform.AVFoundation.AVCaptureInput
import platform.AVFoundation.AVCaptureMovieFileOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureSessionPreset1280x720
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVErrorRecordingSuccessfullyFinishedKey
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeAudio
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.defaultDeviceWithDeviceType
import platform.CoreGraphics.CGRectZero
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.QuartzCore.CATransaction
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

private const val PORTRAIT_ANGLE = 90.0

@OptIn(ExperimentalForeignApi::class)
internal class AvClipRecorder : ClipRecorder {
    override var canSwitchCamera by mutableStateOf(false)
        private set
    override var isUnavailable by mutableStateOf(false)
        private set
    override var recordedMillis by mutableStateOf<Long?>(null)
        private set

    val session = AVCaptureSession()
    private val output = AVCaptureMovieFileOutput()

    // Configurar y arrancar la sesión bloquea, así que se hace siempre fuera del hilo principal.
    private val queue = dispatch_queue_create("com.composemediafeed.camera", null)

    // AVFoundation no retiene el delegado mientras graba.
    private var delegate: RecordingDelegate? = null

    override suspend fun bind(useFront: Boolean) {
        val front = camera(AVCaptureDevicePositionFront)
        val back = camera(AVCaptureDevicePositionBack)
        canSwitchCamera = front != null && back != null
        val device = (if (useFront) front else back) ?: back ?: front
        if (device == null || !configure(device)) {
            isUnavailable = true
            return
        }
        try {
            while (true) {
                if (recordedMillis != null) {
                    recordedMillis = (CMTimeGetSeconds(output.recordedDuration) * 1_000).toLong()
                }
                delay(200)
            }
        } finally {
            stop()
            dispatch_async(queue) { session.stopRunning() }
        }
    }

    override fun start(path: String, onFinished: (usable: Boolean) -> Unit) {
        if (recordedMillis != null || !session.isRunning()) return
        recordedMillis = 0
        val recording = RecordingDelegate { usable ->
            delegate = null
            recordedMillis = null
            onFinished(usable)
        }
        delegate = recording
        output.startRecordingToOutputFileURL(NSURL.fileURLWithPath(path), recordingDelegate = recording)
    }

    override fun stop() {
        if (output.isRecording()) output.stopRecording()
    }

    private suspend fun configure(device: AVCaptureDevice): Boolean = suspendCancellableCoroutine { continuation ->
        dispatch_async(queue) {
            session.beginConfiguration()
            session.inputs.filterIsInstance<AVCaptureInput>().forEach(session::removeInput)
            if (session.canSetSessionPreset(AVCaptureSessionPreset1280x720)) {
                session.sessionPreset = AVCaptureSessionPreset1280x720
            }
            val hasVideo = addInput(device)
            // El micrófono es opcional: sin permiso, el vídeo se graba sin sonido.
            if (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeAudio) == AVAuthorizationStatusAuthorized) {
                AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeAudio)?.let(::addInput)
            }
            if (output !in session.outputs && session.canAddOutput(output)) {
                output.maxRecordedDuration = CMTimeMake(value = MAX_CLIP_MILLIS, timescale = 1_000)
                session.addOutput(output)
            }
            output.connectionWithMediaType(AVMediaTypeVideo)?.run {
                if (isVideoRotationAngleSupported(PORTRAIT_ANGLE)) videoRotationAngle = PORTRAIT_ANGLE
            }
            session.commitConfiguration()
            if (hasVideo) session.startRunning()
            continuation.resume(hasVideo)
        }
    }

    private fun addInput(device: AVCaptureDevice): Boolean {
        val input = AVCaptureDeviceInput.deviceInputWithDevice(device, error = null) ?: return false
        if (!session.canAddInput(input)) return false
        session.addInput(input)
        return true
    }

    private fun camera(position: AVCaptureDevicePosition): AVCaptureDevice? =
        AVCaptureDevice.defaultDeviceWithDeviceType(
            AVCaptureDeviceTypeBuiltInWideAngleCamera,
            mediaType = AVMediaTypeVideo,
            position = position,
        )
}

@OptIn(ExperimentalForeignApi::class)
private class RecordingDelegate(
    private val onFinished: (usable: Boolean) -> Unit,
) : NSObject(), AVCaptureFileOutputRecordingDelegateProtocol {
    override fun captureOutput(
        output: AVCaptureFileOutput,
        didFinishRecordingToOutputFileAtURL: NSURL,
        fromConnections: List<*>,
        error: NSError?,
    ) {
        // Llegar a la duración máxima también se notifica como error, pero el archivo es válido.
        val finished = error?.userInfo?.get(AVErrorRecordingSuccessfullyFinishedKey)
        val usable = error == null || finished == true || (finished as? NSNumber)?.boolValue == true
        dispatch_async(dispatch_get_main_queue()) { onFinished(usable) }
    }
}

@Composable
internal actual fun rememberClipRecorder(): ClipRecorder = remember { AvClipRecorder() }

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun CameraPreview(recorder: ClipRecorder, modifier: Modifier) {
    val session = (recorder as AvClipRecorder).session
    UIKitView(
        factory = { PreviewView(session) },
        modifier = modifier,
        properties = UIKitInteropProperties(interactionMode = null, isNativeAccessibilityEnabled = false),
    )
}

@OptIn(ExperimentalForeignApi::class)
private class PreviewView(session: AVCaptureSession) : UIView(frame = CGRectZero.readValue()) {
    private val previewLayer = AVCaptureVideoPreviewLayer(session = session)

    init {
        previewLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
        layer.addSublayer(previewLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        CATransaction.begin()
        CATransaction.setDisableActions(true)
        previewLayer.frame = bounds
        CATransaction.commit()
    }
}
