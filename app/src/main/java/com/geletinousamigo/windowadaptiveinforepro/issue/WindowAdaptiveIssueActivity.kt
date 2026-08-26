package com.geletinousamigo.windowadaptiveinforepro.issue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.geletinousamigo.windowadaptiveinforepro.ui.AdaptiveReproScreen
import com.geletinousamigo.windowadaptiveinforepro.ui.theme.WindowAdaptiveInfoReproTheme

class WindowAdaptiveIssueActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WindowAdaptiveInfoReproTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AdaptiveReproScreen(
                        activityName = "Issue Activity (With configChanges)",
                        isConfigChangesEnabled = true
                    )
                }
            }
        }
    }
}
