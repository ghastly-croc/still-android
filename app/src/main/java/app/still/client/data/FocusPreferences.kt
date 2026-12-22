package app.still.client.data

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class AccentTone(
    val id: String,
    val label: String,
    val hex: String,
    val color: Color,
    val onColor: Color
) {
    PURE("pure", "Pure", "#F4F4F5", Color(0xFFF4F4F5), Color(0xFF000000)),
    SAGE("sage", "Sage", "#A7C4B5", Color(0xFFA7C4B5), Color(0xFF08120D)),
    ICE("ice", "Ice", "#9CC5E8", Color(0xFF9CC5E8), Color(0xFF07131E)),
    AMBER("amber", "Amber", "#E6C28B", Color(0xFFE6C28B), Color(0xFF1A1205));

    companion object {
        fun fromId(id: String?): AccentTone =
            entries.firstOrNull { it.id == id } ?: PURE
    }
}

data class FocusSettings(
    val hideOnlineDots: Boolean = true,
    val hideReadReceipts: Boolean = true,
    val hideStoriesAndNotes: Boolean = true,
    val monochromeReels: Boolean = false,
    val hideReelCountsAndComments: Boolean = true,
    val accentTone: AccentTone = AccentTone.PURE
)

class FocusPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("still_focus_prefs", Context.MODE_PRIVATE)

    fun load(): FocusSettings = FocusSettings(
        hideOnlineDots = prefs.getBoolean(KEY_HIDE_ONLINE, true),
        hideReadReceipts = prefs.getBoolean(KEY_HIDE_SEEN, true),
        hideStoriesAndNotes = prefs.getBoolean(KEY_HIDE_STORIES, true),
        monochromeReels = prefs.getBoolean(KEY_MONO_REELS, false),
        hideReelCountsAndComments = prefs.getBoolean(KEY_HIDE_REEL_CLUTTER, true),
        accentTone = AccentTone.fromId(prefs.getString(KEY_ACCENT, AccentTone.PURE.id))
    )

    fun save(settings: FocusSettings) {
        prefs.edit()
            .putBoolean(KEY_HIDE_ONLINE, settings.hideOnlineDots)
            .putBoolean(KEY_HIDE_SEEN, settings.hideReadReceipts)
            .putBoolean(KEY_HIDE_STORIES, settings.hideStoriesAndNotes)
            .putBoolean(KEY_MONO_REELS, settings.monochromeReels)
            .putBoolean(KEY_HIDE_REEL_CLUTTER, settings.hideReelCountsAndComments)
            .putString(KEY_ACCENT, settings.accentTone.id)
            .apply()
    }

    private companion object {
        const val KEY_HIDE_ONLINE = "hide_online_dots"
        const val KEY_HIDE_SEEN = "hide_read_receipts"
        const val KEY_HIDE_STORIES = "hide_stories_notes"
        const val KEY_MONO_REELS = "monochrome_reels"
        const val KEY_HIDE_REEL_CLUTTER = "hide_reel_clutter"
        const val KEY_ACCENT = "accent_tone"
    }
}
