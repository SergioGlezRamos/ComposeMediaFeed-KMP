package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect

/** Reproduce un único vídeo en bucle mientras la pantalla está visible. */
@Composable
fun LoopingVideo(uri: String, modifier: Modifier = Modifier) {
    val createPlayer = rememberVideoPlayerFactory()
    val player = remember(uri) { createPlayer().apply { load(uri) } }
    DisposableEffect(player) { onDispose { player.release() } }
    LifecycleStartEffect(player) {
        player.play()
        onStopOrDispose { player.pause() }
    }
    VideoSurface(player, posterUri = null, modifier)
}
