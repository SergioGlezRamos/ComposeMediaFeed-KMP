package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.coroutines.delay
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.AVPlayerLooper
import platform.AVFoundation.AVQueuePlayer
import platform.AVFoundation.muted
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.seekToTime
import platform.CoreGraphics.CGRectZero
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSURL
import platform.QuartzCore.CATransaction
import platform.UIKit.UIView

@OptIn(ExperimentalForeignApi::class)
internal class AvVideoPlayer : VideoPlayer {
    val player = AVQueuePlayer.queuePlayerWithItems(emptyList<Any>())
    private var looper: AVPlayerLooper? = null

    override var hasFrame by mutableStateOf(false)

    override fun load(uri: String) {
        clear()
        val url = NSURL.URLWithString(uri) ?: return
        looper = AVPlayerLooper.playerLooperWithPlayer(player, templateItem = AVPlayerItem(uRL = url))
    }

    override fun play() = player.play()

    override fun pause() = player.pause()

    override fun seekToStart() = player.seekToTime(CMTimeMake(value = 0, timescale = 1))

    override fun setMuted(muted: Boolean) {
        player.muted = muted
    }

    override fun release() {
        player.pause()
        clear()
    }

    private fun clear() {
        looper?.disableLooping()
        looper = null
        player.removeAllItems()
        hasFrame = false
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberVideoPlayerFactory(): () -> VideoPlayer = remember {
    // Permite que los vídeos suenen aunque el iPhone esté en silencio.
    AVAudioSession.sharedInstance().run {
        setCategory(AVAudioSessionCategoryPlayback, error = null)
        setActive(true, error = null)
    };
    { AvVideoPlayer() }
}

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun PlayerSurface(player: VideoPlayer, modifier: Modifier) {
    val avPlayer = player as AvVideoPlayer
    val view = remember(avPlayer) { PlayerView(avPlayer.player) }
    UIKitView(
        factory = { view },
        modifier = modifier,
        // Los gestos los gestiona Compose.
        properties = UIKitInteropProperties(interactionMode = null, isNativeAccessibilityEnabled = false),
    )
    LaunchedEffect(avPlayer, avPlayer.hasFrame) {
        while (!avPlayer.hasFrame) {
            if (view.playerLayer.isReadyForDisplay()) avPlayer.hasFrame = true else delay(30)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class PlayerView(player: AVQueuePlayer) : UIView(frame = CGRectZero.readValue()) {
    val playerLayer: AVPlayerLayer = AVPlayerLayer.playerLayerWithPlayer(player)

    init {
        playerLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
        layer.addSublayer(playerLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        // Sin esto, el vídeo se estira con una animación cada vez que cambia el tamaño.
        CATransaction.begin()
        CATransaction.setDisableActions(true)
        playerLayer.frame = bounds
        CATransaction.commit()
    }
}
