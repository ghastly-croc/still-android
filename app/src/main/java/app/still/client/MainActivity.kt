package app.still.client

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.still.client.data.FocusPreferences
import app.still.client.data.FocusSettings
import app.still.client.ui.FocusScreen
import app.still.client.ui.StillWebView
import app.still.client.ui.theme.StillPalette
import app.still.client.ui.theme.StillTheme
import app.still.client.web.FocusInjector
import app.still.client.web.RouteGuard

private enum class StillTab(val label: String, val icon: ImageVector) {
    MESSAGES("Messages", Icons.Outlined.ChatBubbleOutline),
    REELS("Reels", Icons.Outlined.PlayCircleOutline),
    FOCUS("Focus", Icons.Outlined.Tune)
}

class MainActivity : ComponentActivity() {
    private lateinit var focusPrefs: FocusPreferences
    private lateinit var sharedWebView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )

        focusPrefs = FocusPreferences(this)
        sharedWebView = WebView(this)

        setContent {
            var settings by remember { mutableStateOf(focusPrefs.load()) }
            var activeTab by remember { mutableStateOf(StillTab.MESSAGES) }

            BackHandler(enabled = true) {
                when {
                    activeTab == StillTab.FOCUS -> activeTab = StillTab.MESSAGES
                    sharedWebView.canGoBack() -> sharedWebView.goBack()
                    else -> finish()
                }
            }

            StillTheme(accentTone = settings.accentTone) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StillPalette.OledBlack)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    containerColor = StillPalette.OledBlack,
                    bottomBar = {
                        StillBottomBar(
                            activeTab = activeTab,
                            settings = settings,
                            onSelectTab = { tab ->
                                activeTab = tab
                                when (tab) {
                                    StillTab.MESSAGES -> {
                                        val current = sharedWebView.url.orEmpty()
                                        if (!current.contains("/direct")) {
                                            sharedWebView.loadUrl(RouteGuard.INBOX_URL)
                                        }
                                    }
                                    StillTab.REELS -> {
                                        val current = sharedWebView.url.orEmpty()
                                        if (!current.contains("/reel")) {
                                            sharedWebView.loadUrl(RouteGuard.REELS_URL)
                                        }
                                    }
                                    StillTab.FOCUS -> Unit
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(StillPalette.OledBlack)
                    ) {
                        // Keep WebView mounted so switching to Focus doesn't lose scroll or login state
                        StillWebView(
                            webView = sharedWebView,
                            settings = settings
                        )

                        if (activeTab == StillTab.FOCUS) {
                            FocusScreen(
                                settings = settings,
                                onSettingsChange = { updated ->
                                    settings = updated
                                    focusPrefs.save(updated)
                                    sharedWebView.evaluateJavascript(
                                        FocusInjector.buildScript(updated),
                                        null
                                    )
                                },
                                onReloadWebView = {
                                    sharedWebView.reload()
                                    activeTab = StillTab.MESSAGES
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        sharedWebView.destroy()
        super.onDestroy()
    }
}

@Composable
private fun StillBottomBar(
    activeTab: StillTab,
    settings: FocusSettings,
    onSelectTab: (StillTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StillPalette.OledBlack)
    ) {
        HorizontalDivider(thickness = 1.dp, color = StillPalette.Border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StillTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val tint = if (selected) settings.accentTone.color else StillPalette.TextDim
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }
    }
}
