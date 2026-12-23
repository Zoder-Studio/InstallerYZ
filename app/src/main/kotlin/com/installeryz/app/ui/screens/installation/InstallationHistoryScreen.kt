package com.installeryz.app.ui.screens.installation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.domain.Installer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Installation History Screen — displays past installation attempts
 * with provider information, success/failure status, and timestamps.
 */
@Composable
fun InstallationHistoryScreen(
    installer: Installer?,
) {
    val history by remember { mutableStateOf<List<com.installeryz.core.database.InstallationHistoryEntity>>(emptyList()) }
    val isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(installer) {
        if (installer != null) {
            val result = withContext(Dispatchers.IO) {
                installer.getInstallationHistory()
            }
            history.value = result
            isLoading.value = false
        } else {
            isLoading.value = false
        }
    }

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
            if (isLoading) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text(
                        text = "Loading history...",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else if (history.isEmpty()) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text(
                        text = "No installation history",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                androidx.compose.material3.LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                ) {
                    items(history) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        ) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Text(
                                    text = item.packageName ?: "Unknown Package",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Provider: ${item.providerId}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = if (item.cancelled) "Cancelled"
                                    else if (item.succeeded) "Success"
                                    else "Failed",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = when {
                                            item.cancelled -> MaterialTheme.colorScheme.onSurfaceVariant
                                            item.succeeded -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.error
                                        }
                                    ),
                                )
                                item.errorMessage?.let { error ->
                                    Text(
                                        text = error,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.error
                                        ),
                                    )
                                }
                                Text(
                                    text = java.text.SimpleDateFormat(
                                        "yyyy-MM-dd HH:mm",
                                        java.util.Locale.getDefault()
                                    ).format(java.util.Date(item.completedAtMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Installation Activity — the main activity that hosts all installation
 * screens and dialogs. Manages the installation state machine.
 */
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
