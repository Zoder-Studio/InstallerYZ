package com.installeryz.app.ui.screens.installation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Spacer
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Source Picker Screen — allows the user to select an APK file to install. */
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
                    colors = MaterialTheme.topAppBarColors(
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
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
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
                        // Launch file picker via SAF
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "application/vnd.android.package-archive"
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                                "application/vnd.android.package-archive",
                                "application/zip",
                            ))
                        }
                        // Launcher would be provided by the activity
                    },
                ) {
                    Text("Browse Files")
                }
                Spacer(
                    modifier = Modifier.height(12.dp)
                )
                Button(
                    onClick = {
                        // Launch share/receive intent
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/vnd.android.package-archive"
                        }
                        // Launcher would be provided by the activity
                    },
                ) {
                    Text("Open Shared File")
                }
            }
        }
    }
}

/**
 * Simple coroutine scope wrapper for composables.
 */
private fun rememberCoroutineScope(): kotlinx.coroutines.CoroutineScope = remember {
    kotlinx.coroutines.CoroutineScope(Dispatchers.Main.immediate)
}
