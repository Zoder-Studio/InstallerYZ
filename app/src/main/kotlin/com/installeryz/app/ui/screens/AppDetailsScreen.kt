package com.installeryz.app.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.installeryz.app.ui.theme.InstallerYzTheme

@Composable
fun AppDetailsScreen(packageName: String) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("App Details") },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "App Details: $packageName",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Overview",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                androidx.compose.material3.Text(
                    text = "Permissions, Security, Technical, Files, and History tabs are available in the full implementation.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
