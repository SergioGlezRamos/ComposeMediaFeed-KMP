package com.composemediafeed.app

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController { App() }

/** Swift no ve los argumentos por defecto de Kotlin. */
fun startKoin() = initKoin()
