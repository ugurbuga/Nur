package com.ugurbuga.nur.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.nur.ui.theme.NurTheme

@Composable
fun HeaderBackgroundGlow(
    modifier: Modifier = Modifier,
    glowColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glowColor,
                        glowColor.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Preview(name = "Header Glow Light")
@Composable
fun HeaderBackgroundGlowLightPreview() {
    NurTheme(darkTheme = false) {
        HeaderBackgroundGlow()
    }
}

@Preview(name = "Header Glow Dark")
@Composable
fun HeaderBackgroundGlowDarkPreview() {
    NurTheme(darkTheme = true) {
        HeaderBackgroundGlow()
    }
}
