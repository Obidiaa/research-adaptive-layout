package com.obidia.risetadaptiflayar.materialdesign

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle

/**
 * App theme. `bodyLarge` (which M3 provides as the default `LocalTextStyle`) is reset to
 * [TextStyle.Default] so every `Text` gets its size/weight/spacing only from its own params,
 * without bodyLarge's 24sp lineHeight and 0.5sp letterSpacing leaking in.
 */
@Composable
fun SonoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = Typography(bodyLarge = TextStyle.Default),
        content = content,
    )
}
