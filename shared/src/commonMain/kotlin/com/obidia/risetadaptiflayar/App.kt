package com.obidia.risetadaptiflayar

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.adaptive.currentSonoraWindowSize
import com.obidia.risetadaptiflayar.navigation.SonoraApp

@Composable
@Preview
fun App() {
    MaterialTheme {
        SonoraApp(windowSize = currentSonoraWindowSize())
    }
}

@Composable
@Preview(widthDp = 390, heightDp = 844)
private fun CompactPreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.Compact) }
}

@Composable
@Preview(widthDp = 720, heightDp = 960)
private fun MediumPreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.Medium) }
}

@Composable
@Preview(widthDp = 840, heightDp = 960)
private fun FoldableUnfoldedPreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.FoldableUnfolded) }
}

@Composable
@Preview(widthDp = 1024, heightDp = 960)
private fun ExpandedPreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.Expanded) }
}

@Composable
@Preview(widthDp = 1366, heightDp = 960)
private fun LargePreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.Large) }
}

@Composable
@Preview(widthDp = 1680, heightDp = 1000)
private fun ExtraLargePreview() {
    MaterialTheme { SonoraApp(windowSize = SonoraWindowSize.ExtraLarge) }
}
