package com.composemediafeed.core.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface as MediaPlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.media3.ui.compose.modifiers.resizeWithContentScale

internal class ExoVideoPlayer(context: Context) : VideoPlayer, Player.Listener {
    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),
            /* handleAudioFocus = */ true,
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    override var hasFrame by mutableStateOf(false)
        private set
    var videoSize by mutableStateOf<Size?>(null)
        private set

    init {
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.addListener(this)
    }

    override fun load(uri: String) {
        player.playWhenReady = false
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
    }

    override fun play() {
        player.playWhenReady = true
    }

    override fun pause() {
        player.playWhenReady = false
    }

    override fun seekToStart() {
        if (player.currentPosition > 0) player.seekTo(0)
    }

    override fun setMuted(muted: Boolean) {
        player.volume = if (muted) 0f else 1f
    }

    override fun release() {
        player.removeListener(this)
        player.release()
    }

    override fun onVideoSizeChanged(videoSize: VideoSize) {
        this.videoSize = videoSize.run {
            if (width > 0 && height > 0) Size(width * pixelWidthHeightRatio, height.toFloat()) else null
        }
    }

    override fun onRenderedFirstFrame() {
        hasFrame = true
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) hasFrame = false
    }
}

@Composable
internal actual fun rememberVideoPlayerFactory(): () -> VideoPlayer {
    val context = LocalContext.current.applicationContext
    return remember(context) { { ExoVideoPlayer(context) } }
}

@OptIn(UnstableApi::class)
@Composable
internal actual fun PlayerSurface(player: VideoPlayer, modifier: Modifier) {
    val exoPlayer = player as ExoVideoPlayer
    Box(modifier, contentAlignment = Alignment.Center) {
        MediaPlayerSurface(
            player = exoPlayer.player,
            surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
            modifier = Modifier.resizeWithContentScale(ContentScale.Crop, exoPlayer.videoSize),
        )
    }
}
