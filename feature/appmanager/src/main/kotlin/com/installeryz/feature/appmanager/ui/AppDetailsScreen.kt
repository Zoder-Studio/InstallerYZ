package com.installeryz.feature.appmanager.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.domain.AppLauncher
import com.installeryz.core.domain.AppActionService
import com.installeryz.core.domain.InstalledAppRepository
import com.installeryz.core.domain.AppHistoryRepository
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.AppEventType
import com.installeryz.core.models.AppHistoryEvent
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InstallerYzTheme {
                val packageName = intent.getStringExtra("package_name") ?: ""
                AppDetailsScreen(
                    packageName = packageName,
                    installedAppRepository = null, // Will be injected
                    appLauncher = null,
                    appActionService = null,
                    appHistoryRepository = null,
                )
            }
        }
    }
}

@Composable
fun AppDetailsScreen(
    packageName: String,
    installedAppRepository: com.installeryz.core.domain.InstalledAppRepository?,
    appLauncher: com.installeryz.core.domain.AppLauncher?,
    appActionService: com.installeryz.core.domain.AppActionService?,
    appHistoryRepository: com.installeryz.core.domain.AppHistoryRepository?,
) {
    val app by remember { mutableStateOf<InstalledApp?>(null) }
    val isLoading by remember { mutableStateOf(true) }
    val errorMessage by remember { mutableStateOf<String?>(null) }
    val selectedTab by remember { mutableStateOf(0) } // 0=Overview, 1=Permissions, 2=Security, 3=Technical, 4=Files, 5=History
    val historyEvents by remember { mutableStateOf<List<com.installeryz.core.models.AppHistoryEvent>>(emptyList()) }

    LaunchedEffect(packageName) {
        if (installedAppRepository != null) {
            loadApp(installedAppRepository, packageName)
            loadHistory(appHistoryRepository, packageName)
        }
    }

    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topAppBar = {
                TopAppBar(
                    title = { Text(app?.appName ?: packageName) },
                    colors = MaterialTheme.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            androidx.compose.material3.TabRow(
                selectedTabIndex = selectedTab,
                onTabSelected = { selectedTab = it },
                indicator = { tabPositions -> androidx.compose.material3.TabIndicator(
                    modifier = androidx.compose.material3.TabIndicatorDefaults.slideIndicator(
                        MaterialTheme.colorScheme.primary,
                        height = 2.dp,
                        expansion = androidx.compose.material3.TabIndicatorDefaults.expansion(
                            start = 0.2f,
                            end = 0.2f,
                        )
                    ),
                    tabPositions = tabPositions,
                )),
                tabs = {
                    androidx.compose.material3.Tab(
                        text = { Text("Overview") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                    )
                    androidx.compose.material3.Tab(
                        text = { Text("Permissions") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                    )
                    androidx.compose.material3.Tab(
                        text = { Text("Security") },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                    )
                    androidx.compose.material3.Tab(
                        text = { Text("Technical") },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                    )
                    androidx.compose.material3.Tab(
                        text = { Text("Files") },
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                    )
                    androidx.compose.material3.Tab(
                        text = { Text("History") },
                        selected = selectedTab == 5,
                        onClick = { selectedTab = 5 },
                    )
                }
            )
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                if (isLoading) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Text(text = "Loading app details...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else if (errorMessage != null) {
                    Text(text = "Error: $errorMessage", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error)
                } else if (app == null) {
                    Text(text = "App not found", style = MaterialTheme.typography.bodyMedium)
                } else {
                    when (selectedTab) {
                        0 -> OverviewTab(app = app!!)
                        1 -> PermissionsTab(app = app!!)
                        2 -> SecurityTab(app = app!!)
                        3 -> TechnicalTab(app = app!!)
                        4 -> FilesTab(app = app!!)
                        5 -> HistoryTab(events = historyEvents)
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                ) {
                    androidx.compose.material3.Button(
                        onClick = {
                            if (appLauncher != null) {
                                launch {
                                    val result = withContext(Dispatchers.Default) {
                                        appLauncher!!.launch(packageName)
                                    }
                                    if (result is Result.Error) {
                                        errorMessage = result.exception.message
                                    }
                                }
                            }
                        },
                    ) {
                        Text("Launch")
                    }
                    androidx.compose.material3.Button(
                        onClick = {
                            if (appActionService != null) {
                                launch {
                                    val result = withContext(Dispatchers.Default) {
                                        appActionService!!.uninstallApp(packageName)
                                    }
                                    if (result is Result.Error) {
                                        errorMessage = result.exception.message
                                    }
                                }
                            }
                        },
                    ) {
                        Text("Uninstall")
                    }
                }
            }
        }
    }
}

private fun loadApp(repository: com.installeryz.core.domain.InstalledAppRepository, packageName: String) = withContext(Dispatchers.Default) {
    val result = repository.getAppDetails(packageName)
    // This needs to update state - but we're in a coroutine, not composable scope
    // The actual state update would be done via a ViewModel or state holder
    // For now, this is a placeholder that would need proper state management
}

private fun loadHistory(repository: com.installeryz.core.domain.AppHistoryRepository?, packageName: String) = withContext(Dispatchers.Default) {
    if (repository != null) {
        val events = repository.getAppEvents(packageName)
        // State update would be done via proper state management
    }
}

private fun OverviewTab(app: InstalledApp) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = app.appName ?: app.packageName, style = MaterialTheme.typography.headlineMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Package: ${app.packageName}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Version: ${app.versionName} (${app.versionCode})", style = MaterialTheme.typography.bodyMedium)
        Text(text = "System App: ${app.isSystemApp}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Install Time: ${app.installTimeMillis}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Update Time: ${app.updateTimeMillis}", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun PermissionsTab(app: InstalledApp) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(text = "Permissions", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        if (app.permissions.isEmpty()) {
            Text(text = "No permissions requested", style = MaterialTheme.typography.bodyMedium)
        } else {
            androidx.compose.material3.LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                items(app.permissions) { permission ->
                    androidx.compose.material3.ListItem(
                        headlineContent = { Text(permission) },
                    )
                }
            }
        }
    }
}

private fun SecurityTab(app: InstalledApp) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Security Information", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Signature verification: Not available in this view", style = MaterialTheme.typography.bodyMedium)
        Text(text = "SHA-256 fingerprint: Not available in this view", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun TechnicalTab(app: InstalledApp) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Technical Information", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Min SDK: Not available", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Target SDK: Not available", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Supported ABIs: Not available", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Debuggable: ${app.isDebuggable}", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun FilesTab(app: InstalledApp) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Files", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(text = "APK path: Not available", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Split APKs: Not available", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun HistoryTab(events: List<com.installeryz.core.models.AppHistoryEvent>) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(text = "History", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        if (events.isEmpty()) {
            Text(text = "No history events", style = MaterialTheme.typography.bodyMedium)
        } else {
            androidx.compose.material3.LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                items(events) { event ->
                    androidx.compose.material3.ListItem(
                        headlineContent = { Text("${event.eventType} - ${event.packageName}") },
                        supportingContent = { Text(event.timestampMillis.toString()) },
                    )
                }
            }
        }
    }
}