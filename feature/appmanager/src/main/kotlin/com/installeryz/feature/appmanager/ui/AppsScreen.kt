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
import androidx.compose.runtime.LauncherEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.core.domain.AppFilterCategory
import com.installeryz.core.domain.InstalledAppSearcher
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InstallerYzTheme {
                AppsScreen(
                    onAppSelected = { packageName ->
                        // Navigate to app details - handled by navigation
                    },
                    onSearch = { query ->
                        // Handle search
                    },
                )
            }
        }
    }
}

@Composable
fun AppsScreen(
    onAppSelected: (packageName: String) -> Unit,
    onSearch: (query: String) -> Unit,
    installedAppSearcher: InstalledAppSearcher? = null,
) {
    val apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    val searchQuery by remember { mutableStateOf("") }
    val selectedCategory by remember { mutableStateOf(AppFilterCategory.ALL) }
    val isLoading by remember { mutableStateOf(false) }
    val errorMessage by remember { mutableStateOf<String?>(null) }

    LauncherEffect(Unit) {
        if (installedAppSearcher != null) {
            loadApps(installedAppSearcher, searchQuery, selectedCategory)
        }
    }

    InstallerYzTheme {
        androidx.compose.material3.Scaffold(
            topAppBar = {
                TopAppBar(
                    title = { Text("Apps") },
                    colors = MaterialTheme.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        ) { innerPadding ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                // Search bar
                androidx.compose.material3.TextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if (installedAppSearcher != null) {
                            launch {
                                loadApps(installedAppSearcher, it, selectedCategory)
                            }
                        }
                    },
                    label = { Text("Search apps...") },
                    leadingIcon = { androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Search,
                        contentDescription = "Search"
                    ) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Filter chips
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    AppFilterCategory.values().forEach { category ->
                        androidx.compose.material3.FilterChip(
                            selected = selectedCategory == category,
                            onCheckedChange = { selected ->
                                selectedCategory = category
                                if (installedAppSearcher != null) {
                                    launch {
                                        loadApps(installedAppSearcher, searchQuery, category)
                                    }
                                }
                            },
                            label = { Text(category.name.replace("_", " ").titlecase()) },
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Content
                if (isLoading) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Text(text = "Loading apps...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else if (errorMessage != null) {
                    androidx.compose.material3.Text(
                        text = "Error: $errorMessage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    )
                } else if (apps.isEmpty()) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Text(text = "No apps found", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    androidx.compose.material3.LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(apps) { app ->
                            androidx.compose.material3.ListItem(
                                modifier = Modifier.fillMaxWidth().clickable { onAppSelected(app.packageName) },
                                headlineContent = { Text(app.appName ?: app.packageName) },
                                supportingContent = { Text(app.packageName) },
                                leadingContent = { androidx.compose.material3.Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Smartphone,
                                    contentDescription = null,
                                ) },
                            )
                            androidx.compose.material3.Divider()
                        }
                    }
                }
            }
        }
    }
}

private fun String.titlecase(): String = if (isEmpty()) this else this[0].uppercase() + substring(1)

private fun loadApps(
    searcher: InstalledAppSearcher,
    query: String,
    category: AppFilterCategory,
) = withContext(Dispatchers.Default) {
    // This would be called from a coroutine scope in the composable
    // Implementation depends on how it's called
}