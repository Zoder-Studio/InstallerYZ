package com.installeryz.core.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager

object DataStoreKeys {
    const val YARAIFY_ENABLED = "yaraify_enabled"
    const val YARAIFY_CONSENT_GRANTED = "yaraify_consent_granted"
    const val LAUNCHER_VISIBLE = "launcher_visible"
    const val LAST_YARA_RULESET_ID = "last_yara_ruleset_id"
    const val PREFERRED_PROVIDER = "preferred_provider"
    const val AUTO_CHECK_UPDATES = "auto_check_updates"
}

/** Typed DataStore for user preferences and feature flags. */
class InstallerDataStore(private val context: Context) {
    private val prefs: SharedPreferences by lazy {
        PreferenceManager.getDefaultSharedPreferences(context)
    }

    val isYaraifyEnabled: Flow<Boolean> = flow { prefs.getBoolean(DataStoreKeys.YARAIFY_ENABLED, false) }
    val isYaraifyConsentGranted: Flow<Boolean> = flow { prefs.getBoolean(DataStoreKeys.YARAIFY_CONSENT_GRANTED, false) }
    val isLauncherVisible: Flow<Boolean> = flow { prefs.getBoolean(DataStoreKeys.LAUNCHER_VISIBLE, true) }
    val lastYaraRuleSetId: Flow<String?> = flow { prefs.getString(DataStoreKeys.LAST_YARA_RULESET_ID, null) }
    val preferredProvider: Flow<String?> = flow { prefs.getString(DataStoreKeys.PREFERRED_PROVIDER, null) }
    val autoCheckUpdates: Flow<Boolean> = flow { prefs.getBoolean(DataStoreKeys.AUTO_CHECK_UPDATES, true) }

    suspend fun setYaraifyEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(DataStoreKeys.YARAIFY_ENABLED, enabled).apply()
    }

    suspend fun grantYaraifyConsent(granted: Boolean) {
        prefs.edit().putBoolean(DataStoreKeys.YARAIFY_CONSENT_GRANTED, granted).apply()
    }

    suspend fun setLauncherVisible(visible: Boolean) {
        prefs.edit().putBoolean(DataStoreKeys.LAUNCHER_VISIBLE, visible).apply()
    }

    suspend fun setLastYaraRuleSetId(id: String?) {
        prefs.edit().putString(DataStoreKeys.LAST_YARA_RULESET_ID, id ?: "").apply()
    }

    suspend fun setPreferredProvider(id: String?) {
        prefs.edit().putString(DataStoreKeys.PREFERRED_PROVIDER, id ?: "").apply()
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        prefs.edit().putBoolean(DataStoreKeys.AUTO_CHECK_UPDATES, enabled).apply()
    }
}
