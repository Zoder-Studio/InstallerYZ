package com.installeryz.feature.appmanager

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import com.installeryz.core.domain.ApkExporter
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ApkExporterImpl(private val context: Context) : ApkExporter {

    override suspend fun export(packageName: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val pm = context.packageManager
                val appInfo = pm.getApplicationInfo(packageName, 0)
                val sourceApk = appInfo.sourceDir
                val apkFile = java.io.File(sourceApk)

                if (!apkFile.exists()) {
                    return@withContext Result.Error(
                        IllegalStateException("APK file not found for $packageName")
                    )
                }

                // Create export directory
                val exportDir = java.io.File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "installeryz_exports"
                )
                exportDir.mkdirs()

                val outputFile = java.io.File(exportDir, "${packageName}_${System.currentTimeMillis()}.apk")

                // Copy APK
                FileInputStream(apkFile).use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }

                // Calculate SHA-256
                val sha256 = computeSha256(outputFile)

                Result.Success(
                    "Exported to ${outputFile.absolutePath} (SHA-256: $sha256)"
                )
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    private fun computeSha256(file: java.io.File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        val hash = digest.digest()
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }
}
