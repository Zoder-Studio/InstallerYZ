package com.installeryz.app.ui.screens.security

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.installeryz.app.ui.theme.InstallerYzTheme

@Composable
fun SecurityScreen() {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Security") },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            Text(
                text = "Security Center",
                modifier = Modifier.padding(innerPadding),
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge
            )
        }
    }
}