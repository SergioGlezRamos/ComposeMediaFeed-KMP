package com.composemediafeed.core.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

/** Vídeo recortado a pantalla completa. Muestra el póster hasta que llega el primer fotograma. */
@Composable
internal fun VideoSurface(player: VideoPlayer?, posterUri: String?, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().clipToBounds().background(Color.Black), contentAlignment = Alignment.Center) {
        if (player != null) PlayerSurface(player, Modifier.fillMaxSize())
        if (player?.hasFrame != true) {
            Box(Modifier.fillMaxSize().background(Color.Black))
            AsyncImage(posterUri, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}
