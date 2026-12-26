package com.installeryz.pkg.downloading

import android.content.Context
import com.installeryz.core.domain.DownloadManager
import com.installeryz.core.domain.DownloadRepository
import com.installeryz.core.domain.DownloadScheduler
import com.installeryz.core.domain.DownloadTask
import com.installeryz.core.domain.Downloader
import com.installeryz.core.models.DownloadRecord
import com.installeryz.core.models.DownloadStatus
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.HashDigest
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.core.network.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import android.util.Base64

class DownloaderImpl(
    private val context: Context,
    private val repository: DownloadRepository,
) : com.installeryz.core.domain.Downloader {

    private val client: OkHttpClient = HttpClient.instance

    override suspend fun download(url: String, destination: String): Result<DownloadRecord> =
        withContext(Dispatchers.IO) {
            try {
                val file = File(destination)
                file.parentFile.mkdirs()

                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Result.Error(IllegalStateException("HTTP ${response.code}: ${response.message}"))
                    } else {
                        val responseBody = response.body
                        if (responseBody == null) {
                            Result.Error(IllegalStateException("Empty response body"))
                        } else {
                            val contentLength = responseBody.contentLength()
                            val byteStream = responseBody.byteStream()
                            val bytes = byteStream.readAllBytes()
                            val sha256Bytes = computeSha256(bytes)

                            File(destination).writeBytes(bytes)

                            Result.Success(DownloadRecord(
                                id = EntityId(java.util.UUID.randomUUID().toString()),
                                url = url,
                                fileName = File(destination).name,
                                destination = destination,
                                totalBytes = contentLength,
                                downloadedBytes = file.length(),
                                sha256 = HashDigest("SHA-256", Base64.encodeToString(sha256Bytes, Base64.NO_WRAP)),
                                status = DownloadStatus.COMPLETED,
                                createdAtMillis = System.currentTimeMillis(),
                                completedAtMillis = System.currentTimeMillis(),
                                errorMessage = null,
                            ))
                        }
                    }
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    private fun computeSha256(bytes: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(bytes)
        return digest.digest()
    }
}

class DownloadManagerImpl(
    private val context: Context,
    private val repository: DownloadRepository,
) : com.installeryz.core.domain.DownloadManager {

    override suspend fun addDownload(
        url: String,
        fileName: String,
        destination: String,
        expectedSha256: String?,
    ): Result<DownloadTask> =
        withContext(Dispatchers.Default) {
            try {
                val id = java.util.UUID.randomUUID().toString()
                val now = System.currentTimeMillis()

                val task = DownloadTask(
                    id = id,
                    url = url,
                    fileName = fileName,
                    destination = destination,
                    mimeType = null,
                    totalBytes = 0,
                    downloadedBytes = 0,
                    progressPercent = 0,
                    downloadSpeed = null,
                    estimatedRemainingSeconds = null,
                    createdAtMillis = now,
                    completedAtMillis = null,
                    status = DownloadStatus.PENDING,
                    errorMessage = null,
                    httpStatus = null,
                    etag = null,
                    lastModified = null,
                    expectedSha256 = expectedSha256,
                    actualSha256 = null,
                    resumeOffset = 0,
                    retryCount = 0,
                    maxRetries = 3,
                )

                repository.insert(task)
                Result.Success(task)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun getDownload(downloadId: String): Result<DownloadTask> =
        withContext(Dispatchers.Default) {
            repository.getById(downloadId)?.let { Result.Success(it) }
                ?: Result.Error(IllegalStateException("Download not found: $downloadId"))
        }

    override suspend fun getAllDownloads(): Result<List<DownloadTask>> =
        withContext(Dispatchers.Default) {
            Result.Success(repository.getAll())
        }

    override suspend fun pauseDownload(downloadId: String): Result<Unit> {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(
                status = DownloadStatus.PAUSED,
            ))
        }
        return Result.Success(Unit)
    }

    override suspend fun resumeDownload(downloadId: String): Result<Unit> {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(
                status = DownloadStatus.RUNNING,
            ))
        }
        return Result.Success(Unit)
    }

    override suspend fun cancelDownload(downloadId: String): Result<Unit> {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(
                status = DownloadStatus.CANCELLED,
            ))
        }
        return Result.Success(Unit)
    }

    override suspend fun retryDownload(downloadId: String): Result<Unit> {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(
                status = DownloadStatus.PENDING,
                retryCount = 0,
                errorMessage = null,
            ))
        }
        return Result.Success(Unit)
    }

    override suspend fun removeDownload(downloadId: String): Result<Unit> {
        repository.delete(downloadId)
        return Result.Success(Unit)
    }

    override suspend fun getDownloadsByStatus(status: DownloadStatus): Result<List<DownloadTask>> =
        withContext(Dispatchers.Default) {
            Result.Success(repository.getByStatus(status))
        }
}

class DownloadSchedulerImpl(
    private val context: Context,
    private val repository: DownloadRepository,
) : com.installeryz.core.domain.DownloadScheduler {

    override suspend fun scheduleDownload(downloadId: String): Unit {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(
                status = DownloadStatus.PENDING,
            ))
        }
        Unit
    }

    override suspend fun cancelScheduledDownload(downloadId: String): Unit {
        repository.getById(downloadId)?.let { task ->
            repository.update(task.copy(status = DownloadStatus.CANCELLED))
        }
        Unit
    }

    override suspend fun resumeAllPendingDownloads(): Unit {
        repository.getByStatus(DownloadStatus.PENDING).forEach { task ->
            repository.update(task.copy(status = DownloadStatus.PENDING))
        }
        Unit
    }
}
