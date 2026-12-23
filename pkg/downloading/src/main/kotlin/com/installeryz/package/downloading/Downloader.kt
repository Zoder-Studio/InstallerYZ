package com.installeryz.pkg.downloading

import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Downloads package files from URLs with resume/retry and checksum verification. */
class Downloader {
    suspend fun download(url: String, destination: String): Result<DownloadRecord> =
        withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("Downloader not yet wired to OkHttp"))
        }
}
