package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/** Reproductor en bucle de cada plataforma. Solo se puede usar desde el hilo principal. */
@Stable
internal interface VideoPlayer {
    /** Indica si ya hay un fotograma que enseñar del vídeo cargado. */
    val hasFrame: Boolean

    fun load(uri: String)
    fun play()
    fun pause()
    fun seekToStart()
    fun setMuted(muted: Boolean)
    fun release()
}

/** Función que crea reproductores. Quien los crea debe liberarlos. */
@Composable
internal expect fun rememberVideoPlayerFactory(): () -> VideoPlayer

/** Pinta el vídeo de [player] recortado para llenar el espacio disponible. */
@Composable
internal expect fun PlayerSurface(player: VideoPlayer, modifier: Modifier = Modifier)
