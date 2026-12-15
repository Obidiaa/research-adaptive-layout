package com.obidia.risetadaptiflayar

import com.obidia.risetadaptiflayar.materialdesign.SonoraTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.adaptive.currentSonoraWindowSize
import com.obidia.risetadaptiflayar.navigation.SonoraApp

@Composable
@Preview
fun App() {
    SonoraTheme {
        SonoraApp(windowSize = currentSonoraWindowSize())
    }
}

@Composable
@Preview(widthDp = 390, heightDp = 844)
private fun CompactPreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.Compact) }
}

@Composable
@Preview(widthDp = 720, heightDp = 960)
private fun MediumPreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.Medium) }
}

@Composable
@Preview(widthDp = 840, heightDp = 960)
private fun UnfoldBookPosturePreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.UnfoldBookPosture) }
}

@Composable
@Preview(widthDp = 840, heightDp = 960)
private fun UnfoldTablePosturePreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.UnfoldTablePosture) }
}

@Composable
@Preview(widthDp = 1024, heightDp = 960)
private fun ExpandedPreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.Expanded) }
}

@Composable
@Preview(widthDp = 1366, heightDp = 960)
private fun LargePreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.Large) }
}

@Composable
@Preview(widthDp = 1680, heightDp = 1000)
private fun ExtraLargePreview() {
    SonoraTheme { SonoraApp(windowSize = SonoraWindowSize.ExtraLarge) }
}
