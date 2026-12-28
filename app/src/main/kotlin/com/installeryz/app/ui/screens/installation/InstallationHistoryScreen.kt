package com.installeryz.app.ui.screens.installation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.domain.Installer

@Composable
fun InstallationHistoryScreen(
    installer: Installer?,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Installation History") },
                    colors = MaterialTheme.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            Text(
                text = "No installation history available",
                modifier = Modifier.padding(innerPadding),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

class InstallationActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Text(
                    text = "Installation Activity",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}