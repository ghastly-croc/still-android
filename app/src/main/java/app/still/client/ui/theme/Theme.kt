package app.still.client.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import app.still.client.data.AccentTone

object StillPalette {
    val OledBlack = Color(0xFF000000)
    val Surface = Color(0xFF0A0A0C)
    val SurfaceElevated = Color(0xFF131317)
    val Border = Color(0xFF1E1E24)
    val TextPrimary = Color(0xFFF4F4F5)
    val TextMuted = Color(0xFF8B8B96)
    val TextDim = Color(0xFF52525B)
}

@Composable
fun StillTheme(
    accentTone: AccentTone = AccentTone.PURE,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentTone.color,
        onPrimary = accentTone.onColor,
        background = StillPalette.OledBlack,
        onBackground = StillPalette.TextPrimary,
        surface = StillPalette.Surface,
        onSurface = StillPalette.TextPrimary,
        surfaceVariant = StillPalette.SurfaceElevated,
        onSurfaceVariant = StillPalette.TextMuted,
        outline = StillPalette.Border
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
