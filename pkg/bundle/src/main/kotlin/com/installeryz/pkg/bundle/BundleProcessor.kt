package com.installeryz.pkg.bundle

import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Processes Android App Bundle (.aab) files using bundletool.
 * 
 * bundletool (com.android.tools.build:bundletool:1.17.0) is used as an external
 * command-line tool for AAB processing. It is not bundled as an Android library
 * dependency due to artifact type incompatibility.
 */
class BundleProcessor {
    suspend fun extractApks(aabPath: String, outputDir: String): Result<List<String>> =
        withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("Bundle processing requires bundletool command-line tool"))
        }
}
