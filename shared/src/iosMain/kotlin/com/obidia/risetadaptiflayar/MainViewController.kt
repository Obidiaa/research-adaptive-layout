package com.obidia.risetadaptiflayar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import com.obidia.risetadaptiflayar.adaptive.IosFoldBridge
import com.obidia.risetadaptiflayar.adaptive.LocalPlatformFoldPosture

fun MainViewController() = ComposeUIViewController {
    CompositionLocalProvider(LocalPlatformFoldPosture provides IosFoldBridge.posture.value) {
        App()
    }
}
