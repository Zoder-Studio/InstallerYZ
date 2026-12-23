package com.installeryz.core.common

import kotlin.time.Duration

/**
 * Common result wrappers and utilities shared across Android-dependent modules.
 * Keeps platform-independent models in :core:models free of Android types.
 */

/** A screen state for Compose UIs: loading/content/empty/error/refreshing. */
sealed interface ScreenState<out T> {
    object Loading : ScreenState<Nothing>
    data class Content<out T>(val data: T) : ScreenState<T>
    object Empty : ScreenState<Nothing>
    data class Error(val message: String, val retry: (() -> Unit)?) : ScreenState<Nothing>
    data class Refreshing<out T>(val data: T?) : ScreenState<T>
}

/** Simple DI holder used by the app composition root before a full DI framework is adopted. */
object ServiceLocator {
    private val services = mutableMapOf<Any, Any>()

    fun <T : Any> register(key: Any, service: T) {
        services[key] = service
    }

    fun <T : Any> get(key: Any): T? = services[key] as? T

    fun clear() {
        services.clear()
    }
}

/** Timeout constants used across the security and network engines. */
object Timeouts {
    const val YARA_SCAN_SECONDS: Long = 120
    const val NETWORK_REQUEST_SECONDS: Long = 30
    const val MALWAREBAZAAR_LOOKUP_SECONDS: Long = 15
}

/** Canonical paths for application-private storage. */
object StoragePaths {
    const val BACKUP_DIR_NAME = "installeryz_backups"
    const val DOWNLOAD_DIR_NAME = "installeryz_downloads"
    const val YARA_RULESETS_DIR_NAME = "yara_rulesets"
}

/**
 * Compute a human-readable byte size string.
 * Pure function; no Android dependency.
 */
fun formatBytes(bytes: Long): String {
    val units = listOf("B", "KB", "MB", "GB", "TB")
    if (bytes <= 0) return "0 B"
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
    val unit = units[digitGroups.coerceAtMost(units.lastIndex)]
    val size = bytes / Math.pow(1024.0, digitGroups.toDouble())
    return String.format("%.2f %s", size, unit)
}

/** Duration formatting for scan/install progress. Pure function. */
fun formatDuration(millis: Long): String {
    val seconds = millis / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return if (minutes > 0) "${minutes}m ${remainingSeconds}s" else "${remainingSeconds}s"
}
