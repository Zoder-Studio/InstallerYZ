package com.installeryz.app.ui.screens.downloads

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DownloadsScreen() {
    InstallerYzTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Downloads") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            Text(
                text = "Download Manager",
                modifier = Modifier.padding(innerPadding),
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
