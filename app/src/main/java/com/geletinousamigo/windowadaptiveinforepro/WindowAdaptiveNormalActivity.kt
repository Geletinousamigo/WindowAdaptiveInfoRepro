package com.geletinousamigo.windowadaptiveinforepro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.HomeIcon
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.SettingsIcon

class WindowAdaptiveNormalActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    AdaptiveNavigationSample(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

enum class Screen {
    HOME,
    SETTINGS
}

@Composable
fun AdaptiveNavigationSample(
    modifier: Modifier = Modifier
) {

    var selectedScreen by remember {
        mutableStateOf(Screen.HOME)
    }

    val windowSizeClass =
        currentWindowAdaptiveInfoV2().windowSizeClass

    val useNavRail =
        windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
        )

    if (useNavRail) {

        Row(
            modifier = modifier.fillMaxSize()
        ) {

            AppNavRail(
                selectedScreen = selectedScreen,
                onScreenSelected = {
                    selectedScreen = it
                }
            )

            Box(
                modifier = modifier.weight(1f)
            ) {
                ScreenContent(selectedScreen)
            }
        }

    } else {

        Column(
            modifier = modifier.fillMaxSize()
        ) {

            Box(
                modifier = Modifier.weight(1f)
            ) {
                ScreenContent(selectedScreen)
            }

            AppNavBar(
                selectedScreen = selectedScreen,
                onScreenSelected = {
                    selectedScreen = it
                }
            )
        }
    }
}

@Composable
fun AppNavBar(
    selectedScreen: Screen,
    onScreenSelected: (Screen) -> Unit
) {

    NavigationBar {

        NavigationBarItem(
            selected = selectedScreen == Screen.HOME,
            onClick = {
                onScreenSelected(Screen.HOME)
            },
            icon = {
                Icon(
                    imageVector = HomeIcon,
                    contentDescription = "Home"
                )
            },
            label = {
                Text("Home")
            }
        )

        NavigationBarItem(
            selected = selectedScreen == Screen.SETTINGS,
            onClick = {
                onScreenSelected(Screen.SETTINGS)
            },
            icon = {
                Icon(
                    imageVector = SettingsIcon,
                    contentDescription = "Settings"
                )
            },
            label = {
                Text("Settings")
            }
        )
    }
}

@Composable
fun AppNavRail(
    selectedScreen: Screen,
    onScreenSelected: (Screen) -> Unit
) {

    NavigationRail {

        NavigationRailItem(
            selected = selectedScreen == Screen.HOME,
            onClick = {
                onScreenSelected(Screen.HOME)
            },
            icon = {
                Icon(
                    imageVector = HomeIcon,
                    contentDescription = "Home"
                )
            },
            label = {
                Text("Home")
            }
        )

        NavigationRailItem(
            selected = selectedScreen == Screen.SETTINGS,
            onClick = {
                onScreenSelected(Screen.SETTINGS)
            },
            icon = {
                Icon(
                    imageVector = SettingsIcon,
                    contentDescription = "Settings"
                )
            },
            label = {
                Text("Settings")
            }
        )
    }
}

@Composable
fun ScreenContent(
    screen: Screen
) {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        when (screen) {

            Screen.HOME -> {
                Text("Home Screen")
            }

            Screen.SETTINGS -> {
                Text("Settings Screen")
            }
        }
    }
}