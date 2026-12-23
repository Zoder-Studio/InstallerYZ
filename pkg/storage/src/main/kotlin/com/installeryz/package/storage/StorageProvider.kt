package com.installeryz.pkg.storage

import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
/** Manages application-private storage for downloaded packages and backups. */
class StorageProvider {
    suspend fun storeFile(bytes: ByteArray, destination: String): Result<String> =
        withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("Storage not yet wired"))
        }
}
