package com.installeryz.pkg.resolution

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.HashDigest
import com.installeryz.core.models.PackageFormat
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import java.io.File
import java.security.MessageDigest
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * Package Source Resolver — resolves a package source URI into a PackageSource
 * with SHA-256 hash and metadata. Supports file://, content://, and shared-file intents.
 */
class PackageResolver(private val context: Context) {

    /**
     * Resolve a package source from a URI obtained via Storage Access Framework,
     * file picker, or share intent. Handles URI permission grants and returns
     * a fully-populated PackageSource.
     */
    suspend fun resolve(sourceUri: String): Result<PackageSource> =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(sourceUri)
                when (uri.scheme) {
                    "file" -> resolveFileUri(uri)
                    "content" -> resolveContentUri(uri)
                    else -> Result.Error(
                        IllegalArgumentException("Unsupported URI scheme: ${uri.scheme}")
                    )
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    private fun resolveFileUri(uri: Uri): Result<PackageSource> {
        val filePath = uri.path
        if (filePath == null) return Result.Error(
            IllegalArgumentException("File URI has no path: $uri")
        )
        val file = File(filePath)
        if (!file.exists()) {
            return Result.Error(IllegalArgumentException("File not found: $filePath"))
        }
        if (!file.isFile) {
            return Result.Error(IllegalArgumentException("Not a file: $filePath"))
        }

        val sha256 = computeSha256(file)
        val format = detectFormat(file)
        val size = file.length()

        return Result.Success(
            PackageSource(
                id = EntityId(value = sha256.value),
                uri = uri.toString(),
                scheme = "file",
                expectedHash = sha256,
                sizeInBytes = size,
            )
        )
    }

    private fun resolveContentUri(uri: Uri): Result<PackageSource> {
        val contentResolver: ContentResolver = context.contentResolver

        // Take persistable URI permission so we can read the file later
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        val streamResult = contentResolver.openInputStream(uri)?.use { inputStream ->
            val tempFile = File.createTempFile("installeryz_resolved_", ".tmp", context.cacheDir)
            inputStream.copyTo(java.io.FileOutputStream(tempFile))

            val sha256 = computeSha256(tempFile)
            val format = detectFormat(tempFile)
            val size = tempFile.length()

            // Clean up temp file
            tempFile.delete()

            Result.Success(
                PackageSource(
                    id = EntityId(value = sha256.value),
                    uri = uri.toString(),
                    scheme = "content",
                    expectedHash = sha256,
                    sizeInBytes = size,
                )
            )
        }
        return streamResult ?: Result.Error(
            IllegalArgumentException("Cannot open content URI: $uri")
        )
    }

    /**
     * Resolve a shared file from an Intent (e.g., from "Share" or "Open with" actions).
     * Extracts the URI from the intent's data or EXTRA_STREAM.
     */
    fun resolveFromShareIntent(intent: Intent): Result<PackageSource> {
        val uri: Uri? = intent.data ?: intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
        if (uri == null) {
            return Result.Error(IllegalArgumentException("No URI found in share intent"))
        }
        // Take URI permission
        context.contentResolver.takePersistableUriPermission(
            uri,
            intent.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        )
        // Run suspend function in a coroutine
        return runBlocking {
            resolve(uri.toString())
        }
    }

    private fun computeSha256(file: File): HashDigest {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read: Int
            while (true) {
                read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        val hash = digest.digest()
        return HashDigest(algorithm = "SHA-256", value = Base64.encodeToString(hash, Base64.NO_WRAP))
    }

    private fun detectFormat(file: File): PackageFormat {
        val name = file.name.lowercase()
        return when {
            name.endsWith(".apk") -> PackageFormat.APK
            name.endsWith(".xapk") -> PackageFormat.XAPK
            name.endsWith(".apks") -> PackageFormat.APKS
            name.endsWith(".aab") -> PackageFormat.AAB
            else -> PackageFormat.UNKNOWN
        }
    }
}
