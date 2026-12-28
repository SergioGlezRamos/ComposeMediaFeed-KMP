package com.composemediafeed.app

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    return ComposeUIViewController { App(versionName = version.orEmpty()) }
}

/** Swift no ve los argumentos por defecto de Kotlin. */
fun startKoin() = initKoin()
