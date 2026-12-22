package app.still.client.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.still.client.data.AccentTone
import app.still.client.data.FocusSettings
import app.still.client.ui.theme.StillPalette

@Composable
fun FocusScreen(
    settings: FocusSettings,
    onSettingsChange: (FocusSettings) -> Unit,
    onReloadWebView: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StillPalette.OledBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Focus",
                color = StillPalette.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Keep the interface calm and intentional.",
                color = StillPalette.TextMuted,
                fontSize = 13.sp
            )
        }

        // Clutter removal toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(StillPalette.Surface)
                .border(1.dp, StillPalette.Border, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionLabel("CLUTTER REMOVAL")

            FocusToggleRow(
                title = "Hide Online Dots",
                subtitle = "Removes green active indicators",
                checked = settings.hideOnlineDots,
                accentTone = settings.accentTone,
                onCheckedChange = { onSettingsChange(settings.copy(hideOnlineDots = it)) }
            )

            FocusToggleRow(
                title = "Hide Read Receipts",
                subtitle = "Removes \"Seen\" pressure in DMs",
                checked = settings.hideReadReceipts,
                accentTone = settings.accentTone,
                onCheckedChange = { onSettingsChange(settings.copy(hideReadReceipts = it)) }
            )

            FocusToggleRow(
                title = "Hide Stories & Notes",
                subtitle = "Keeps the inbox purely text-first",
                checked = settings.hideStoriesAndNotes,
                accentTone = settings.accentTone,
                onCheckedChange = { onSettingsChange(settings.copy(hideStoriesAndNotes = it)) }
            )

            FocusToggleRow(
                title = "Strip Reel Clutter",
                subtitle = "Hides comment button and numeric counts",
                checked = settings.hideReelCountsAndComments,
                accentTone = settings.accentTone,
                onCheckedChange = { onSettingsChange(settings.copy(hideReelCountsAndComments = it)) }
            )

            FocusToggleRow(
                title = "Monochrome Reels",
                subtitle = "Subtle grayscale filter reduces visual hook",
                checked = settings.monochromeReels,
                accentTone = settings.accentTone,
                onCheckedChange = { onSettingsChange(settings.copy(monochromeReels = it)) }
            )
        }

        // Accent tone selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(StillPalette.Surface)
                .border(1.dp, StillPalette.Border, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel("ACCENT TONE")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccentTone.entries.forEach { tone ->
                    val selected = tone == settings.accentTone
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StillPalette.SurfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (selected) tone.color else StillPalette.Border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSettingsChange(settings.copy(accentTone = tone)) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(tone.color)
                        )
                        Text(
                            text = tone.label,
                            fontSize = 12.sp,
                            color = if (selected) StillPalette.TextPrimary else StillPalette.TextMuted
                        )
                    }
                }
            }
        }

        // Quick maintenance action
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StillPalette.SurfaceElevated)
                .border(1.dp, StillPalette.Border, RoundedCornerShape(14.dp))
                .clickable { onReloadWebView() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Re-apply rules & reload page",
                color = StillPalette.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = StillPalette.TextDim,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun FocusToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentTone: AccentTone,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = StillPalette.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = StillPalette.TextMuted,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accentTone.onColor,
                checkedTrackColor = accentTone.color,
                uncheckedThumbColor = StillPalette.TextMuted,
                uncheckedTrackColor = StillPalette.SurfaceElevated,
                uncheckedBorderColor = StillPalette.Border
            )
        )
    }
}
