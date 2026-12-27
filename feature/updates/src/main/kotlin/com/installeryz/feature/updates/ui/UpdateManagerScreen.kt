package com.installeryz.feature.updates.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.installeryz.core.domain.UpdateManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateManagerScreen(
    updateManager: UpdateManager? = null,
) {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Update Manager") })
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                Text(text = "Update Manager", style = MaterialTheme.typography.bodyMedium)
                if (updateManager == null) {
                    Text(text = "Update Manager not initialized", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
