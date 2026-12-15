package com.composemediafeed.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import platform.UIKit.UIApplication
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.setStatusBarStyle

// Requiere UIViewControllerBasedStatusBarAppearance = NO en Info.plist.
@Composable
internal actual fun SystemBarIcons(dark: Boolean) {
    LaunchedEffect(dark) {
        UIApplication.sharedApplication.setStatusBarStyle(
            if (dark) UIStatusBarStyleLightContent else UIStatusBarStyleDarkContent,
            animated = true,
        )
    }
}
