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
import com.installeryz.core.domain.AppFilterCategory
import com.installeryz.core.domain.InstalledAppSearcher
import com.installeryz.core.models.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
class AppsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppsScreen(
                    onAppSelected = { },
                    onSearch = { },
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppsScreen(
    onAppSelected: (packageName: String) -> Unit,
    onSearch: (query: String) -> Unit,
    installedAppSearcher: InstalledAppSearcher? = null,
) {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Apps") })
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                Text(text = "Apps List", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
