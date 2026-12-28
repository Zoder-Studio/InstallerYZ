package com.installeryz.app.ui.screens.installation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.models.PackageSource

@Composable
fun PackagePreviewScreen(
    packageName: String,
    versionName: String?,
    versionCode: Int?,
    permissions: List<String>,
    isDebuggable: Boolean,
    onProceed: () -> Unit,
    onCancel: () -> Unit,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Package Preview") },
                    colors = MaterialTheme.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                Text(
                    text = packageName,
                    style = MaterialTheme.typography.titleLarge,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(8.dp)
                )
                Text(
                    text = "Version: $versionName ($versionCode)",
                    style = MaterialTheme.typography.bodyMedium,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Permissions",
                    style = MaterialTheme.typography.titleMedium,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(8.dp)
                )
                if (permissions.isEmpty()) {
                    Text(
                        text = "No permissions requested",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        permissions.forEach { perm ->
                            Text(
                                text = perm,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                if (isDebuggable) {
                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                    Text(
                        text = "\u26A0 Debuggable build",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        ),
                    )
                }

                Spacer(
                    modifier = Modifier.height(32.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                ) {
                    Button(
                        onClick = onCancel,
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onProceed,
                    ) {
                        Text("Continue to Security Check")
                    }
                }
            }
        }
    }
}