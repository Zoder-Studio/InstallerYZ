package com.installeryz.feature.updates.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import com.installeryz.core.domain.UpdateManager

@OptIn(ExperimentalMaterial3Api::class)
class UpdateManagerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                UpdateManagerScreen(updateManager = /* injected via DI */ null)
            }
        }
    }
}
