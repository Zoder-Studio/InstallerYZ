package com.installeryz.app.ui.screens.installation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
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
import androidx.compose.runtime.LauncherEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Source Picker Screen — allows the user to select an APK file to install.
 * Supports local file picker (SAF) and share intent integration.
 */
@Composable
fun SourcePickerScreen(
    onPackageSelected: (sourceUri: String) -> Unit,
    onError: (message: String) -> Unit,
) {
    var pickerLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }
    var shareLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }

    LauncherEffect(Unit) {
        // Launchers are initialized in the activity via rememberLauncherForActivityResult
        // and passed in via parameters. This effect is a placeholder for future use.
    }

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
                            putExtra(
                                Intent.EXTRA_MIME_TYPES,
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/zip",
                                )
                            )
                        }
                        pickerLauncher?.launch(intent)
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
                        shareLauncher?.launch(intent)
                    },
                ) {
                    Text("Open Shared File")
                }
            }
        }
    }
}

/**
 * Provides the activity result launchers to the SourcePickerScreen.
 * This composable should be placed in the activity where the launchers
 * have access to the Activity context.
 */
@Composable
fun SourcePickerLaunchers(
    onActivityResult: (requestCode: Int, resultCode: Int, data: android.content.Intent?) -> Unit,
    onPackageSelected: (sourceUri: String) -> Unit,
    onError: (message: String) -> Unit,
) {
    // File picker result launcher
    var pickerLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }
    pickerLauncher = remember {
        ActivityResultLauncher(
            contract = ActivityResultContracts.StartActivityForResult(),
            onResult = { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data?.let { uri ->
                        onPackageSelected(uri.toString())
                    }
                }
            }
        )
    }

    // Share intent result launcher
    var shareLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }
    shareLauncher = remember {
        ActivityResultLauncher(
            contract = ActivityResultContracts.StartActivityForResult(),
            onResult = { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data?.let { uri ->
                        onPackageSelected(uri.toString())
                    }
                }
            }
        )
    }

    // Empty content - launchers are registered via side effect
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.fillMaxSize())
}

/**
 * Simple coroutine scope wrapper for composables.
 */
private fun rememberCoroutineScope(): CoroutineScope = remember {
    CoroutineScope(Dispatchers.Main.immediate)
}