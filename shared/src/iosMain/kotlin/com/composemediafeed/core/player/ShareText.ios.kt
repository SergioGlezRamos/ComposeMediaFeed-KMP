package com.composemediafeed.core.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import platform.UIKit.UIActivityViewController

@Composable
internal actual fun rememberShareText(): (String) -> Unit {
    val controller = LocalUIViewController.current
    return remember(controller) {
        { text ->
            controller.presentViewController(
                UIActivityViewController(activityItems = listOf(text), applicationActivities = null),
                animated = true,
                completion = null,
            )
        }
    }
}
