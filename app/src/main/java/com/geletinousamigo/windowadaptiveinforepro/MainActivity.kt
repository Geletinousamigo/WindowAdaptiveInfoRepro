package com.geletinousamigo.windowadaptiveinforepro

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationDashboard(
                        onNavigateToNormal = {
                            startActivity(Intent(this, WindowAdaptiveNormalActivity::class.java))
                        },
                        onNavigateToIssue = {
                            startActivity(Intent(this, WindowAdaptiveIssueActivity::class.java))
                        },
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun NavigationDashboard(
    onNavigateToNormal: () -> Unit,
    onNavigateToIssue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "WindowAdaptiveInfo Repro",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNavigateToNormal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Launch Normal Activity (Working)")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNavigateToIssue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Launch Issue Activity (Nav3 Bug)")
        }
    }
}
