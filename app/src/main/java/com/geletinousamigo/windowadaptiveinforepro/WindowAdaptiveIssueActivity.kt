package com.geletinousamigo.windowadaptiveinforepro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.HomeIcon
import com.geletinousamigo.windowadaptiveinforepro.ui.icons.SettingsIcon
import com.geletinousamigo.windowadaptiveinforepro.ui.theme.WindowAdaptiveInfoReproTheme

class WindowAdaptiveIssueActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            WindowAdaptiveInfoReproTheme {

                SharedTransitionLayout {

                    val backStack = remember {
                        mutableStateListOf<NavKey>(Home)
                    }
                    val windowSizeClass =
                        currentWindowAdaptiveInfoV2().windowSizeClass

                    val responsiveNavigationSceneDecoratorStrategy =
                        rememberResponsiveNavigationSceneDecoratorStrategy<NavKey>(
                            sharedTransitionScope = this,
                            windowSizeClass = windowSizeClass,
                            navBar = {
                                AppNavBar(
                                    selected = backStack.last(),
                                    onSelected = {
                                        backStack.clear()
                                        backStack.add(it)
                                    }
                                )
                            },
                            navRail = {
                                AppNavRail(
                                    selected = backStack.last(),
                                    onSelected = {
                                        backStack.clear()
                                        backStack.add(it)
                                    }
                                )
                            }
                        )

                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->

                        NavDisplay(
                            modifier = Modifier.padding(innerPadding),
                            backStack = backStack,
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                }
                            },
                            sceneDecoratorStrategies = listOf(
                                responsiveNavigationSceneDecoratorStrategy
                            ),
                            entryProvider = entryProvider {

                                entry<Home> {
                                    HomeNavKey()
                                }

                                entry<Settings> {
                                    SettingsNavKey()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

data object Home : NavKey

data object Settings : NavKey

@Composable
fun AppNavBar(
    selected: NavKey,
    onSelected: (NavKey) -> Unit
) {

    NavigationBar {

        NavigationBarItem(
            selected = selected == Home,
            onClick = {
                onSelected(Home)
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
            selected = selected == Settings,
            onClick = {
                onSelected(Settings)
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
    selected: NavKey,
    onSelected: (NavKey) -> Unit
) {

    NavigationRail {

        NavigationRailItem(
            selected = selected == Home,
            onClick = {
                onSelected(Home)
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
            selected = selected == Settings,
            onClick = {
                onSelected(Settings)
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
fun HomeNavKey() {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Text("Home NavKey")
    }
}

@Composable
fun SettingsNavKey() {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Text("Settings NavKey")
    }
}
