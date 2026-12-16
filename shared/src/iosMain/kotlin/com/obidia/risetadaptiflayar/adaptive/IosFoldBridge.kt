package com.obidia.risetadaptiflayar.adaptive

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

/**
 * Receives hinge readings from the Swift host (`FoldAwareViewController` in iosApp, which uses
 * iOS 27.1's `UIHingeInteraction` and the `.division` reserved region) and exposes them to Compose.
 *
 * Swift: `IosFoldBridge.shared.update(isHalfOpened:foldWidth:foldHeight:)`
 */
object IosFoldBridge {
    internal val posture: MutableState<PlatformFoldPosture> = mutableStateOf(PlatformFoldPosture.Flat)

    fun update(isHalfOpened: Boolean, foldWidth: Double, foldHeight: Double) {
        val next = PlatformFoldPosture.from(isHalfOpened, foldWidth, foldHeight)
        if (posture.value != next) posture.value = next
    }
}
