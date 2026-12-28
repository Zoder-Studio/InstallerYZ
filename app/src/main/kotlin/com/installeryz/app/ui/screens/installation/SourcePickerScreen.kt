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
import kotlinx.coroutines.withContext

@Composable
fun SourcePickerScreen(
    onPackageSelected: (sourceUri: String) -> Unit,
    onError: (message: String) -> Unit,
) {
    var pickerLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }
    var shareLauncher by remember { mutableStateOf<ActivityResultLauncher<Intent>>?() }

    LauncherEffect(Unit) {
        // Launchers are initialized in the activity via rememberLauncherForActivityResult
    }

    InstallerYzTheme {
        Scaffold(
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

@Composable
fun SourcePickerLaunchers(
    onActivityResult: (requestCode: Int, resultCode: Int, data: android.content.Intent?) -> Unit,
    onPackageSelected: (sourceUri: String) -> Unit,
    onError: (message: String) -> Unit,
) {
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

    Spacer(modifier = Modifier.fillMaxSize())
}

private fun rememberCoroutineScope(): CoroutineScope = remember {
    CoroutineScope(Dispatchers.Main.immediate)
}