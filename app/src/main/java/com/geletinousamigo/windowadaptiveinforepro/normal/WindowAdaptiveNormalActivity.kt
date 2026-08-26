package com.geletinousamigo.windowadaptiveinforepro.normal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.geletinousamigo.windowadaptiveinforepro.ui.AdaptiveReproScreen
import com.geletinousamigo.windowadaptiveinforepro.ui.theme.WindowAdaptiveInfoReproTheme

class WindowAdaptiveNormalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WindowAdaptiveInfoReproTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AdaptiveReproScreen(
                        activityName = "Normal Activity (No configChanges)",
                        isConfigChangesEnabled = false
                    )
                }
            }
        }
    }
}
