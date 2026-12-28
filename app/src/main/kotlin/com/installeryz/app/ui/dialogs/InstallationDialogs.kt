package com.installeryz.app.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Dialog
import androidx.compose.material3.DialogProperties
import androidx.compose.material3.ExperimentalMaterialApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.models.PackageSource

/**
 * Installation Confirmation Dialog.
 *
 * Retains the approved structure with the exact confirmation title:
 * "DO YOU WANT INSTALL THIS APP?"
 *
 * Never bypasses security restrictions — if securityBlocked is true,
 * the Install button is disabled.
 */
@Composable
fun InstallationConfirmationDialog(
    source: PackageSource?,
    securityBlocked: Boolean,
    requiresConfirmation: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = null
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DO YOU WANT INSTALL THIS APP?",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
                Text(
                    text = "Package: ${source?.uri}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (securityBlocked) {
                    Text(
                        text = "Installation blocked by security policy",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else if (requiresConfirmation) {
                    Text(
                        text = "Security review required. Continue?",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onConfirm() },
                    enabled = !securityBlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (securityBlocked) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text("Install")
                }
                Spacer(
                    modifier = Modifier.height(8.dp)
                )
                Button(
                    onClick = { onCancel() },
                    colors = ButtonDefaults.textButtonColors()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

/**
 * Installation Progress Dialog.
 *
 * Displays truthful progress and provider information — no simulated progress.
 */
@Composable
fun InstallationProgressDialog(
    providerName: String,
    progress: Float,
    statusMessage: String,
    onCancel: () -> Unit,
    dismissOnBackPress: Boolean = true,
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = null
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Installing via $providerName",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
                androidx.compose.material3.LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(
                    modifier = Modifier.height(12.dp)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onCancel() },
                    colors = ButtonDefaults.textButtonColors()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

/**
 * Installation Result Dialog.
 *
 * Distinguishes success, failure, and cancellation.
 */
@Composable
fun InstallationResultDialog(
    succeeded: Boolean,
    cancelled: Boolean,
    packageName: String?,
    errorMessage: String?,
    providerId: String?,
    onDismiss: () -> Unit
) {
    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topBar = null
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (cancelled) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Cancel,
                        contentDescription = "Cancelled",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Installation Cancelled",
                        style = MaterialTheme.typography.titleLarge
                    )
                } else if (succeeded) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Installation Successful",
                        style = MaterialTheme.typography.titleLarge
                    )
                    packageName?.let {
                        Text(
                            text = "Installed: $it",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Error,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Installation Failed",
                        style = MaterialTheme.typography.titleLarge
                    )
                    errorMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                providerId?.let { pid ->
                    Text(
                        text = "Provider: $pid",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onDismiss() },
                    colors = ButtonDefaults.textButtonColors()
                ) {
                    Text("OK")
                }
            }
        }
    }
}