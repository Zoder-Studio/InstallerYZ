package com.installeryz.core.domain

import android.content.Context
import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Update source that reads metadata from a local JSON file. */
class LocalFileUpdateSource(
    private val context: Context,
    override val id: String,
    override val name: String,
    private val filePath: String,
) : UpdateSource {

    override val type: UpdateSourceType = UpdateSourceType.LOCAL_FILE
    override val enabled: Boolean = true

    override suspend fun checkForUpdates(): Result<List<UpdateMetadata>> =
        withContext(Dispatchers.IO) {
            try {
                val file = java.io.File(filePath)
                if (!file.exists()) {
                    Result.Error(IllegalStateException("Metadata file not found: $filePath"))
                } else {
                    val json = file.readText()
                    val metadata = parseMetadata(json)
                    Result.Success(metadata)
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun getUpdateMetadata(packageName: String): Result<UpdateMetadata?> =
        withContext(Dispatchers.IO) {
            try {
                val file = java.io.File(filePath)
                if (!file.exists()) {
                    Result.Success(null)
                } else {
                    val json = file.readText()
                    val metadataList = parseMetadata(json)
                    Result.Success(metadataList.find { it.packageName == packageName })
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun refresh(): Result<Unit> = Result.Success(Unit)

    private fun parseMetadata(json: String): List<UpdateMetadata> {
        // Metadata parsing requires a JSON library. This source returns empty
        // list until properly configured with a JSON parser.
        return emptyList()
    }
}

/** Update source that fetches metadata from a remote URL. */
class RemoteUpdateSource(
    private val context: Context,
    override val id: String,
    override val name: String,
    private val metadataUrl: String,
) : UpdateSource {

    override val type: UpdateSourceType = UpdateSourceType.DIRECT_URL
    override val enabled: Boolean = false // Disabled by default until configured

    override suspend fun checkForUpdates(): Result<List<UpdateMetadata>> =
        Result.Error(IllegalStateException("Remote update source not configured: $id"))

    override suspend fun getUpdateMetadata(packageName: String): Result<UpdateMetadata?> =
        Result.Success(null)

    override suspend fun refresh(): Result<Unit> = Result.Success(Unit)
}
