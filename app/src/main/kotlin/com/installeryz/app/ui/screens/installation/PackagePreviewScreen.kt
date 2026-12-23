package com.installeryz.app.ui.screens.installation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.models.PackageSource

/**
 * Package Preview Screen — displays analyzed package information before installation.
 * Shows package name, version, permissions, and security status.
 */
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
                horizontalAlignment = Alignment.CenterHorizontally,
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
                    androidx.compose.foundation.layout.Column(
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
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                    Text(
                        text = "⚠️ Debuggable build",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        ),
                    )
                }

                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(32.dp)
                )

                androidx.compose.foundation.layout.Row(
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

/**
 * Security Check Screen — displays security scan results before installation.
 * CRITICAL findings block installation; HIGH requires confirmation.
 */
@Composable
fun SecurityCheckScreen(
    criticalCount: Int,
    highCount: Int,
    mediumCount: Int,
    lowCount: Int,
    isBlocked: Boolean,
    requiresConfirmation: Boolean,
    onProceed: () -> Unit,
    onCancel: () -> Unit,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Security Check") },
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
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isBlocked) {
                    Text(
                        text = "⛔ Installation Blocked",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.error
                        ),
                    )
                    Text(
                        text = "Critical security findings prevent installation.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else if (requiresConfirmation) {
                    Text(
                        text = "⚠️ Security Review Required",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.error
                        ),
                    )
                    Text(
                        text = "$highCount high-severity finding(s) detected. Please confirm installation.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        text = "✅ Security Check Passed",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.primary
                        ),
                    )
                    Text(
                        text = "No critical security findings detected.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Text(
                    text = "Findings Summary",
                    style = MaterialTheme.typography.titleMedium,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(8.dp)
                )

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "$criticalCount",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = MaterialTheme.colorScheme.error
                            ),
                        )
                        Text(
                            text = "Critical",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "$highCount",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = MaterialTheme.colorScheme.error
                            ),
                        )
                        Text(
                            text = "High",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "$mediumCount",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = MaterialTheme.colorScheme.primary
                            ),
                        )
                        Text(
                            text = "Medium",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "$lowCount",
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = MaterialTheme.colorScheme.secondary
                            ),
                        )
                        Text(
                            text = "Low",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(32.dp)
                )

                if (isBlocked) {
                    Button(
                        onClick = onCancel,
                        enabled = false,
                    ) {
                        Text("Install (Blocked)")
                    }
                } else {
                    androidx.compose.foundation.layout.Row(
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
                            Text("Install Anyway")
                        }
                    }
                }
            }
        }
    }
}
