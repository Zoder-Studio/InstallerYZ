package com.installeryz.app.ui.screens.installation

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.domain.Installer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Source Picker Screen — allows the user to select an APK file to install.
 */
@Composable
fun SourcePickerScreen(
    onPackageSelected: (sourceUri: String) -> Unit,
    onError: (message: String) -> Unit,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Select APK") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Select an APK file to install",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "application/vnd.android.package-archive"
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                                "application/vnd.android.package-archive",
                                "application/zip",
                            ))
                        }
                    },
                ) {
                    Text("Browse Files")
                }
                Spacer(
                    modifier = Modifier.height(12.dp)
                )
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/vnd.android.package-archive"
                        }
                    },
                ) {
                    Text("Open Shared File")
                }
            }
        }
    }
}

/**
 * Installation History Screen — displays past installation attempts.
 */
@Composable
fun InstallationHistoryScreen(
    installer: Installer?,
) {
    val historyState = remember { mutableStateOf<List<com.installeryz.core.database.InstallationHistoryEntity>>(emptyList()) }
    val history = historyState.value
    val isLoadingState = remember { mutableStateOf(true) }
    val isLoading = isLoadingState.value

    LaunchedEffect(installer) {
        isLoadingState.value = false
    }

    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Installation History") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "Loading history...",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else if (history.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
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
                    items(items = history) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        ) {
                            Column(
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
                                item.errorMessage?.let { errorMsg ->
                                    Text(
                                        text = errorMsg,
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
 * screens and dialogs.
 */
class InstallationActivity : Activity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
