package com.installeryz.app.ui.screens.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme

@Composable
fun HomeScreen() {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Home") },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            Text(
                text = "InstallerYZ Home",
                modifier = Modifier.padding(innerPadding),
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge
            )
        }
    }
}