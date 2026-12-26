package com.installeryz.feature.appmanager.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.installeryz.core.domain.AppLauncher
import com.installeryz.core.domain.AppActionService
import com.installeryz.core.domain.InstalledAppRepository
import com.installeryz.core.domain.AppHistoryRepository

@OptIn(ExperimentalMaterial3Api::class)
class AppDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val packageName = intent.getStringExtra("package_name") ?: ""
                AppDetailsScreen(
                    packageName = packageName,
                    installedAppRepository = null,
                    appLauncher = null,
                    appActionService = null,
                    appHistoryRepository = null,
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppDetailsScreen(
    packageName: String,
    installedAppRepository: InstalledAppRepository?,
    appLauncher: AppLauncher?,
    appActionService: AppActionService?,
    appHistoryRepository: AppHistoryRepository?,
) {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(packageName) })
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                Text(text = "App Details: $packageName", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
