package com.installeryz.app.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Dialog
import androidx.compose.material3.DismissDirection
import androidx.compose.material3.ExperimentalMaterialApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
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
    source: PackageSource,
    securityBlocked: Boolean,
    requiresConfirmation: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = false,
) {
    InstallerYzTheme {
        Dialog(
            onDismissRequest = { if (dismissOnBackPress) onCancel() },
            properties = androidx.compose.material3.DialogProperties(
                dismissDirection = if (dismissOnBackPress) DismissDirection.Horizontal else DismissDirection.None
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DO YOU WANT INSTALL THIS APP?",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(16.dp)
                )
                Text(
                    text = "Package: ${source.uri}",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                )
                if (securityBlocked) {
                    androidx.compose.material3.Text(
                        text = "Installation blocked by security policy",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    )
                } else if (requiresConfirmation) {
                    androidx.compose.material3.Text(
                        text = "Security review required. Continue?",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    )
                }
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onConfirm() },
                    enabled = !securityBlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (securityBlocked) {
                            androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        } else {
                            androidx.compose.material3.MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text("Install")
                }
                androidx.compose.foundation.layout.Spacer(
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
 * Displays truthful progress and provider information — no simulated progress.
 */
@Composable
fun InstallationProgressDialog(
    providerName: String,
    progress: Float, // 0..1
    statusMessage: String,
    onCancel: () -> Unit,
    dismissOnBackPress: Boolean = true,
) {
    InstallerYzTheme {
        Dialog(
            onDismissRequest = { if (dismissOnBackPress) onCancel() },
            properties = androidx.compose.material3.DialogProperties(
                dismissDirection = if (dismissOnBackPress) DismissDirection.Horizontal else DismissDirection.None
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Installing via $providerName",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(16.dp)
                )
                Text(
                    text = statusMessage,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(16.dp)
                )
                androidx.compose.material3.LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(12.dp)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onCancel() },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

/**
 * Installation Result Dialog.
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
        Dialog(
            onDismissRequest = { onDismiss() },
            properties = androidx.compose.material3.DialogProperties(
                dismissDirection = DismissDirection.Horizontal
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (cancelled) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Cancel,
                        contentDescription = "Cancelled",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Installation Cancelled",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                    )
                } else if (succeeded) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Installation Successful",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                    )
                    packageName?.let {
                        Text(
                            text = "Installed: $it",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Error,
                        contentDescription = "Error",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Installation Failed",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                    )
                    errorMessage?.let {
                        Text(
                            text = it,
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                providerId?.let { pid ->
                    Text(
                        text = "Provider: $pid",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(24.dp)
                )
                Button(
                    onClick = { onDismiss() },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors()
                ) {
                    Text("OK")
                }
            }
        }
    }
}
