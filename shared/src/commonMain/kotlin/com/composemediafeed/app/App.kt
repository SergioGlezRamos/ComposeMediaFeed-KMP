package com.composemediafeed.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.model.ThemeMode
import org.koin.compose.viewmodel.koinViewModel

/** Punto de entrada común. No pinta nada hasta conocer el tema elegido. */
@Composable
fun App(versionName: String) {
    val viewModel = koinViewModel<MainViewModel>()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    themeMode?.let { mode ->
        CmfAppContent(
            darkTheme = if (mode == ThemeMode.SYSTEM) systemDark else mode == ThemeMode.DARK,
            versionName = versionName,
        )
    }
}
