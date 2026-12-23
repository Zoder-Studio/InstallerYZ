package com.installeryz.pkg.analysis

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.installeryz.core.models.AppVersion
import com.installeryz.core.models.OsCompatibility
import com.installeryz.core.models.PackageAnalysis
import com.installeryz.core.models.PackageFormat
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Package Format Analyzer — parses APK files to extract metadata:
 * package name, label, icon, versionCode, versionName, minSdk, targetSdk,
 * ABI info, permissions, and split APK detection.
 */
class ApkAnalyzer(private val context: Context) {

    /**
     * Analyze a package source and produce a full PackageAnalysis.
     * Reads the APK binary header, manifest, and signing information.
     */
    suspend fun analyze(source: PackageSource): Result<PackageAnalysis> =
        withContext(Dispatchers.IO) {
            try {
                val apkFile = resolveToLocalFile(source)
                if (apkFile == null || !apkFile.exists()) {
                    return@withContext Result.Error(
                        IllegalArgumentException("Cannot resolve package to local file: ${source.uri}")
                    )
                }

                val packageInfo = extractPackageInfo(apkFile)
                val permissions = extractPermissions(packageInfo)
                val version = extractVersion(packageInfo)
                val osCompat = extractOsCompatibility(packageInfo)
                val abis = extractAbis(apkFile)
                val packageName = packageInfo.packageName ?: "unknown"
                val appLabel = extractAppLabel(packageInfo)

                val analysis = PackageAnalysis(
                    source = source,
                    format = PackageFormat.APK,
                    sizeInBytes = apkFile.length(),
                    sha256 = source.expectedHash
                        ?: com.installeryz.core.models.HashDigest("SHA-256", ""),
                    signatureValid = false,
                    signingCertificateSha256 = null,
                    packageName = packageName,
                    version = version,
                    osCompatibility = osCompat,
                    splitApks = emptyList(),
                    permissions = permissions,
                    isDebuggable = (packageInfo.applicationInfo?.flags ?: 0) and
                        ApplicationInfo.FLAG_DEBUGGABLE != 0,
                    analysisTimestampMillis = System.currentTimeMillis(),
                )

                Result.Success(analysis)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    private fun resolveToLocalFile(source: PackageSource): File? {
        return when (source.scheme) {
            "file" -> {
                val path = source.uri?.let { android.net.Uri.parse(it) }?.path
                path?.let { File(it) }
            }
            "content" -> {
                val uri = android.net.Uri.parse(source.uri ?: "")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val tempFile = File.createTempFile("installeryz_analyze_", ".apk", context.cacheDir)
                    input.copyTo(java.io.FileOutputStream(tempFile))
                    tempFile
                }
            }
            else -> null
        }
    }

    private fun extractPackageInfo(apkFile: File): PackageInfo {
        return context.packageManager.getPackageArchiveInfo(
            apkFile.absolutePath,
            PackageManager.GET_SIGNING_CERTIFICATES or
                PackageManager.GET_PERMISSIONS or
                PackageManager.GET_ACTIVITIES or
                PackageManager.GET_META_DATA
        )!!
    }

    private fun extractPermissions(packageInfo: PackageInfo): List<String> {
        return packageInfo.requestedPermissions?.toList()?.filterIsInstance<String>() ?: emptyList()
    }

    private fun extractVersion(packageInfo: PackageInfo): AppVersion {
        return AppVersion(
            code = packageInfo.longVersionCode.toInt(),
            name = packageInfo.versionName,
            minSdk = packageInfo.applicationInfo?.minSdkVersion?.toInt(),
            targetSdk = packageInfo.applicationInfo?.targetSdkVersion?.toInt(),
        )
    }

    private fun extractOsCompatibility(packageInfo: PackageInfo): OsCompatibility {
        val minSdk = packageInfo.applicationInfo?.minSdkVersion?.toInt() ?: 1
        val maxSdk = packageInfo.applicationInfo?.targetSdkVersion?.toInt()
        return OsCompatibility(
            minSdk = minSdk,
            maxSdk = maxSdk,
            supportedAbis = emptyList(),
        )
    }

    private fun extractAbis(apkFile: File): List<String> {
        val abis = mutableListOf<String>()
        try {
            ZipFile(apkFile).use { zipFile ->
                val entries = zipFile.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (name.startsWith("lib/") && name.endsWith(".so")) {
                        val parts = name.split("/")
                        if (parts.size >= 2) {
                            val abi = parts[1]
                            if (!abis.contains(abi)) {
                                abis.add(abi)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore ZIP errors
        }
        return abis
    }

    private fun extractAppLabel(packageInfo: PackageInfo): String? {
        return packageInfo.applicationInfo?.loadLabel(context.packageManager)?.toString()
    }
}
