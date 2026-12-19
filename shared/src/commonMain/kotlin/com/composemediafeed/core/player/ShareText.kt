package com.composemediafeed.core.player

import androidx.compose.runtime.Composable

/** Función que abre el menú del sistema para compartir un texto. */
@Composable
internal expect fun rememberShareText(): (String) -> Unit
