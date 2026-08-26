package com.geletinousamigo.windowadaptiveinforepro.ui

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.HomeIcon
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.SettingsIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ScreenTab {
    HOME,
    SETTINGS
}

@Composable
fun AdaptiveReproScreen(
    activityName: String,
    isConfigChangesEnabled: Boolean
) {
    var selectedScreen by remember { mutableStateOf(ScreenTab.HOME) }

    // 1. Read Adaptive Info (Material3 Adaptive)
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val windowSizeClass = adaptiveInfo.windowSizeClass
    val isAdaptiveWidthMediumOrExpanded = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
    )
    val isAdaptiveHeightMediumOrExpanded = windowSizeClass.isHeightAtLeastBreakpoint(
        WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND
    )
    val useNavRail = isAdaptiveWidthMediumOrExpanded

    // 2. Read Configuration (Android Framework)
    val configuration = LocalConfiguration.current
    val configWidth = configuration.screenWidthDp
    val configHeight = configuration.screenHeightDp
    val orientation = if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        "LANDSCAPE"
    } else {
        "PORTRAIT"
    }

    // 3. Detect Race Condition: LocalConfiguration already reports landscape (>600dp),
    // but currentWindowAdaptiveInfoV2() still reports Compact (isWidthAtLeastBreakpoint(600) == false)
    val isDesynced = configWidth > 600 && !isAdaptiveWidthMediumOrExpanded

    // Telemetry & Event Tracking
    var mismatchCount by remember { mutableIntStateOf(0) }
    var recompositionCount by remember { mutableIntStateOf(0) }
    val eventLogs = remember { mutableStateListOf<String>() }

    recompositionCount++

    LaunchedEffect(isDesynced, configWidth, isAdaptiveWidthMediumOrExpanded) {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        val adaptiveDesc = if (isAdaptiveWidthMediumOrExpanded) "MEDIUM/EXPANDED (>=600dp)" else "COMPACT (<600dp)"
        if (isDesynced) {
            mismatchCount++
            val log = "[$time] ❌ DESYNC #$mismatchCount: configWidth=${configWidth}dp, adaptiveInfo=$adaptiveDesc"
            eventLogs.add(0, log)
        } else {
            val log = "[$time] ✅ SYNC: configWidth=${configWidth}dp, adaptiveInfo=$adaptiveDesc ($orientation)"
            eventLogs.add(0, log)
        }
        if (eventLogs.size > 20) {
            eventLogs.removeAt(eventLogs.lastIndex)
        }
    }

    val backgroundColor = if (isDesynced) {
        Color(0xFFD32F2F) // Large RED Column when desynced
    } else {
        Color(0xFF2E7D32) // Large GREEN Column when in sync
    }

    val statusTitle = if (isDesynced) {
        "⚠️ RACE CONDITION DETECTED!"
    } else {
        "✅ IN SYNC"
    }

    val statusSubtitle = if (isDesynced) {
        "LocalConfiguration is Landscape (${configWidth}dp), but Adaptive library still reports COMPACT!"
    } else {
        "LocalConfiguration and Adaptive WindowSizeClass are synchronized."
    }

    // UI Structure: NavRail on wide/expanded, BottomBar on compact
    Scaffold(
        bottomBar = {
            if (!useNavRail) {
                AppNavBar(
                    selected = selectedScreen,
                    onSelected = { selectedScreen = it }
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavRail) {
                AppNavRail(
                    selected = selectedScreen,
                    onSelected = { selectedScreen = it }
                )
            }

            // Main Content Area with Adaptive Diagnostics & Color
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.8f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activityName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isConfigChangesEnabled) "configChanges: ON" else "configChanges: OFF",
                                color = if (isConfigChangesEnabled) Color(0xFFFF8A80) else Color(0xFFA7FFEB),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Status Banner
                Text(
                    text = statusTitle,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Text(
                    text = statusSubtitle,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Current Navigation Component State
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Navigation Component:",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (useNavRail) "NavigationRail (Left)" else "NavigationBar (Bottom)",
                            color = if (useNavRail) Color.Cyan else Color.Yellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Live Telemetry Values Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.75f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "📊 LIVE VALUES",
                            color = Color.Yellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        HorizontalDivider(color = Color.Gray.copy(alpha = 0.4f))

                        ValueRow(
                            label = "1. configWidth (LocalConfiguration):",
                            value = "${configWidth} dp (Orientation: $orientation)",
                            highlight = configWidth > 600
                        )

                        ValueRow(
                            label = "2. Adaptive Width Status (isWidthAtLeastBreakpoint 600dp):",
                            value = if (isAdaptiveWidthMediumOrExpanded) "MEDIUM/EXPANDED (>=600dp)" else "COMPACT (<600dp)",
                            highlight = isDesynced
                        )

                        ValueRow(
                            label = "Configuration Screen Dimensions:",
                            value = "${configWidth} x ${configHeight} dp"
                        )

                        ValueRow(
                            label = "WindowSizeClass (Raw):",
                            value = "$windowSizeClass"
                        )

                        ValueRow(
                            label = "Android SDK:",
                            value = "API ${Build.VERSION.SDK_INT} (${Build.VERSION.RELEASE})"
                        )

                        ValueRow(
                            label = "Mismatch Occurrences:",
                            value = "$mismatchCount",
                            highlight = mismatchCount > 0
                        )
                    }
                }

                // Selected Tab Screen Content
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "📱 Selected Tab: ${selectedScreen.name}",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (selectedScreen == ScreenTab.HOME) {
                                "Home Screen content is loaded. Rotate your device to test Navbar <-> NavRail switching."
                            } else {
                                "Settings Screen content is loaded. Navigation state is preserved across rotations."
                            },
                            color = Color.DarkGray,
                            fontSize = 13.sp
                        )
                    }
                }

                // Recent Transitions Log
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.85f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📜 Recent Transitions Log",
                                color = Color.Cyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            Button(
                                onClick = {
                                    eventLogs.clear()
                                    mismatchCount = 0
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.DarkGray
                                ),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Clear", fontSize = 10.sp, color = Color.White)
                            }
                        }

                        HorizontalDivider(color = Color.Gray.copy(alpha = 0.4f))

                        if (eventLogs.isEmpty()) {
                            Text(
                                text = "No events logged yet. Rotate device to test.",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            eventLogs.forEach { logEntry ->
                                Text(
                                    text = logEntry,
                                    color = if (logEntry.contains("DESYNC")) Color(0xFFFF6B6B) else Color(0xFF81C784),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AppNavBar(
    selected: ScreenTab,
    onSelected: (ScreenTab) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selected == ScreenTab.HOME,
            onClick = { onSelected(ScreenTab.HOME) },
            icon = {
                Icon(imageVector = HomeIcon, contentDescription = "Home")
            },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == ScreenTab.SETTINGS,
            onClick = { onSelected(ScreenTab.SETTINGS) },
            icon = {
                Icon(imageVector = SettingsIcon, contentDescription = "Settings")
            },
            label = { Text("Settings") }
        )
    }
}

@Composable
fun AppNavRail(
    selected: ScreenTab,
    onSelected: (ScreenTab) -> Unit
) {
    NavigationRail {
        NavigationRailItem(
            selected = selected == ScreenTab.HOME,
            onClick = { onSelected(ScreenTab.HOME) },
            icon = {
                Icon(imageVector = HomeIcon, contentDescription = "Home")
            },
            label = { Text("Home") }
        )
        NavigationRailItem(
            selected = selected == ScreenTab.SETTINGS,
            onClick = { onSelected(ScreenTab.SETTINGS) },
            icon = {
                Icon(imageVector = SettingsIcon, contentDescription = "Settings")
            },
            label = { Text("Settings") }
        )
    }
}

@Composable
private fun ValueRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Column(modifier = Modifier.padding(vertical = 1.dp)) {
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 11.sp
        )
        Text(
            text = value,
            color = if (highlight) Color(0xFFFF5252) else Color.White,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
    }
}
