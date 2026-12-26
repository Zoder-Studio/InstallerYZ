package com.installeryz.feature.downloads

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
import com.installeryz.core.domain.DownloadManager

@OptIn(ExperimentalMaterial3Api::class)
class DownloadsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DownloadsScreen(downloadManager = null)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DownloadsScreen(
    downloadManager: com.installeryz.core.domain.DownloadManager?,
) {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Downloads") })
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                Text(text = "Downloads List", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
