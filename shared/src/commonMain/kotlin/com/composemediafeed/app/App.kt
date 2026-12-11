package com.composemediafeed.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.composemediafeed.core.designsystem.theme.CmfTheme

/** Punto de entrada común de las dos aplicaciones. */
@Composable
fun App() {
    CmfTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(Modifier.fillMaxSize()) {}
    }
}
