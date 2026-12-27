package com.installeryz.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import com.installeryz.core.models.*

class AppDatabase private constructor(
    private val context: Context,
    private val helper: SQLiteOpenHelper
) {
    private var _installedAppDao: InstalledAppDao? = null
    private var _installationHistoryDao: InstallationHistoryDao? = null
    private var _malwareScanDao: MalwareScanDao? = null
    private var _yaraRuleSetDao: YaraRuleSetDao? = null
    private var _threatIntelligenceDao: ThreatIntelligenceDao? = null
    private var _appHistoryEventDao: AppHistoryEventDao? = null
    private var _downloadDao: DownloadDao? = null
    private var _updateHistoryDao: UpdateHistoryDao? = null
    private var _updateSettingsDao: UpdateSettingsDao? = null
    private var _backupDao: BackupDao? = null
    private var _restoreDao: RestoreDao? = null
    private var _backupSettingsDao: BackupSettingsDao? = null
    private var _providerPriorityDao: ProviderPriorityDao? = null
    private var _providerSettingsDao: ProviderSettingsDao? = null
    private var _providerOperationDao: ProviderOperationDao? = null
    private var _securityScanDao: SecurityScanDao? = null
    private var _securityPolicyDao: SecurityPolicyDao? = null
    private var _securitySettingsDao: SecuritySettingsDao? = null

    fun installedAppDao(): InstalledAppDao {
        _installedAppDao ?: run { _installedAppDao = InstalledAppDaoImpl(helper.writableDatabase) }
        return _installedAppDao!!
    }

    fun installationHistoryDao(): InstallationHistoryDao {
        _installationHistoryDao ?: run { _installationHistoryDao = InstallationHistoryDaoImpl(helper.writableDatabase) }
        return _installationHistoryDao!!
    }

    fun malwareScanDao(): MalwareScanDao {
        _malwareScanDao ?: run { _malwareScanDao = MalwareScanDaoImpl(helper.writableDatabase) }
        return _malwareScanDao!!
    }

    fun yaraRuleSetDao(): YaraRuleSetDao {
        _yaraRuleSetDao ?: run { _yaraRuleSetDao = YaraRuleSetDaoImpl(helper.writableDatabase) }
        return _yaraRuleSetDao!!
    }

    fun threatIntelligenceDao(): ThreatIntelligenceDao {
        _threatIntelligenceDao ?: run { _threatIntelligenceDao = ThreatIntelligenceDaoImpl(helper.writableDatabase) }
        return _threatIntelligenceDao!!
    }

    fun appHistoryEventDao(): AppHistoryEventDao {
        _appHistoryEventDao ?: run { _appHistoryEventDao = AppHistoryEventDaoImpl(helper.writableDatabase) }
        return _appHistoryEventDao!!
    }

    fun downloadDao(): DownloadDao {
        _downloadDao ?: run { _downloadDao = DownloadDaoImpl(helper.writableDatabase) }
        return _downloadDao!!
    }

    fun updateHistoryDao(): UpdateHistoryDao {
        _updateHistoryDao ?: run { _updateHistoryDao = UpdateHistoryDaoImpl(helper.writableDatabase) }
        return _updateHistoryDao!!
    }

    fun updateSettingsDao(): UpdateSettingsDao {
        _updateSettingsDao ?: run { _updateSettingsDao = UpdateSettingsDaoImpl(helper.writableDatabase) }
        return _updateSettingsDao!!
    }

    fun backupDao(): BackupDao {
        _backupDao ?: run { _backupDao = BackupDaoImpl(helper.writableDatabase) }
        return _backupDao!!
    }

    fun restoreDao(): RestoreDao {
        _restoreDao ?: run { _restoreDao = RestoreDaoImpl(helper.writableDatabase) }
        return _restoreDao!!
    }

    fun backupSettingsDao(): BackupSettingsDao {
        _backupSettingsDao ?: run { _backupSettingsDao = BackupSettingsDaoImpl(helper.writableDatabase) }
        return _backupSettingsDao!!
    }

    fun providerPriorityDao(): ProviderPriorityDao {
        _providerPriorityDao ?: run { _providerPriorityDao = ProviderPriorityDaoImpl(helper.writableDatabase) }
        return _providerPriorityDao!!
    }

    fun providerSettingsDao(): ProviderSettingsDao {
        _providerSettingsDao ?: run { _providerSettingsDao = ProviderSettingsDaoImpl(helper.writableDatabase) }
        return _providerSettingsDao!!
    }

    fun providerOperationDao(): ProviderOperationDao {
        _providerOperationDao ?: run { _providerOperationDao = ProviderOperationDaoImpl(helper.writableDatabase) }
        return _providerOperationDao!!
    }

    fun securityScanDao(): SecurityScanDao {
        _securityScanDao ?: run { _securityScanDao = SecurityScanDaoImpl(helper.writableDatabase) }
        return _securityScanDao!!
    }

    fun securityPolicyDao(): SecurityPolicyDao {
        _securityPolicyDao ?: run { _securityPolicyDao = SecurityPolicyDaoImpl(helper.writableDatabase) }
        return _securityPolicyDao!!
    }

    fun securitySettingsDao(): SecuritySettingsDao {
        _securitySettingsDao ?: run { _securitySettingsDao = SecuritySettingsDaoImpl(helper.writableDatabase) }
        return _securitySettingsDao!!
    }

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val helper = AppDatabaseOpenHelper(context.applicationContext)
                val instance = AppDatabase(context.applicationContext, helper)
                INSTANCE = instance
                instance
            }
        }
    }
}

private class AppDatabaseOpenHelper(context: Context) :
    SQLiteOpenHelper(context, "installeryz.db", null, 6) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS installed_apps (
                packageName TEXT PRIMARY KEY,
                versionCode INTEGER NOT NULL,
                versionName TEXT,
                appName TEXT,
                iconData BLOB,
                isSystemApp INTEGER NOT NULL DEFAULT 0,
                installTimeMillis INTEGER NOT NULL,
                updateTimeMillis INTEGER NOT NULL,
                is_hidden INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS installation_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                package_name TEXT,
                provider_id TEXT NOT NULL,
                succeeded INTEGER NOT NULL DEFAULT 0,
                cancelled INTEGER NOT NULL DEFAULT 0,
                error_message TEXT,
                completed_at_millis INTEGER NOT NULL,
                source_uri TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS malware_scans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                package_name TEXT,
                sha256_hash TEXT,
                scan_timestamp_millis INTEGER NOT NULL,
                is_blocked INTEGER NOT NULL DEFAULT 0,
                requires_confirmation INTEGER NOT NULL DEFAULT 0,
                critical_count INTEGER NOT NULL DEFAULT 0,
                high_count INTEGER NOT NULL DEFAULT 0,
                medium_count INTEGER NOT NULL DEFAULT 0,
                low_count INTEGER NOT NULL DEFAULT 0,
                info_count INTEGER NOT NULL DEFAULT 0,
                report_json TEXT NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS malware_detections (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                scan_id INTEGER NOT NULL,
                source TEXT NOT NULL,
                severity TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT,
                rule_id TEXT,
                detection_timestamp_millis INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS yara_rule_sets (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                version TEXT NOT NULL,
                sha256_algorithm TEXT NOT NULL,
                sha256_value TEXT NOT NULL,
                compiled_checksum TEXT,
                is_last_known_good INTEGER NOT NULL DEFAULT 0,
                is_active INTEGER NOT NULL DEFAULT 0,
                created_at_millis INTEGER NOT NULL,
                source_url TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS threat_intelligence_cache (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                hash_algorithm TEXT NOT NULL,
                hash_value TEXT NOT NULL,
                provider TEXT NOT NULL,
                response_json TEXT NOT NULL,
                cached_at_millis INTEGER NOT NULL,
                expires_at_millis INTEGER NOT NULL,
                UNIQUE(hash_algorithm, hash_value)
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS app_history_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                package_name TEXT NOT NULL,
                package_label TEXT,
                event_type TEXT NOT NULL,
                details TEXT,
                timestamp_millis INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS download_tasks (
                id TEXT PRIMARY KEY,
                url TEXT NOT NULL,
                file_name TEXT NOT NULL,
                destination TEXT NOT NULL,
                mime_type TEXT,
                total_bytes INTEGER NOT NULL DEFAULT 0,
                downloaded_bytes INTEGER NOT NULL DEFAULT 0,
                progress_percent INTEGER NOT NULL DEFAULT 0,
                download_speed INTEGER,
                estimated_remaining_seconds INTEGER,
                created_at_millis INTEGER NOT NULL,
                completed_at_millis INTEGER,
                status TEXT NOT NULL DEFAULT 'PENDING',
                error_message TEXT,
                http_status INTEGER,
                etag TEXT,
                last_modified TEXT,
                expected_sha256 TEXT,
                actual_sha256 TEXT,
                resume_offset INTEGER NOT NULL DEFAULT 0,
                retry_count INTEGER NOT NULL DEFAULT 0,
                max_retries INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS update_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                package_name TEXT NOT NULL,
                app_name TEXT,
                previous_version_code INTEGER NOT NULL,
                previous_version_name TEXT,
                new_version_code INTEGER NOT NULL,
                new_version_name TEXT,
                source_id TEXT NOT NULL,
                source_name TEXT NOT NULL,
                download_status TEXT NOT NULL DEFAULT 'PENDING',
                verification_status TEXT NOT NULL DEFAULT 'PENDING',
                installation_status TEXT NOT NULL DEFAULT 'PENDING',
                timestamp_millis INTEGER NOT NULL,
                error_message TEXT,
                sha256 TEXT,
                download_task_id TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS update_settings (
                id INTEGER PRIMARY KEY DEFAULT 1,
                auto_check_enabled INTEGER NOT NULL DEFAULT 0,
                check_interval_hours INTEGER NOT NULL DEFAULT 24,
                check_on_wifi_only INTEGER NOT NULL DEFAULT 1,
                battery_aware INTEGER NOT NULL DEFAULT 1,
                last_check_millis INTEGER,
                next_check_millis INTEGER,
                last_successful_check_millis INTEGER
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS backups (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                backup_id TEXT NOT NULL,
                backup_file_name TEXT NOT NULL,
                backup_type TEXT NOT NULL,
                destination_uri TEXT,
                creation_timestamp_millis INTEGER NOT NULL,
                package_count INTEGER NOT NULL,
                total_size_bytes INTEGER NOT NULL,
                integrity_status TEXT NOT NULL DEFAULT 'NOT_VERIFIED',
                encryption_status TEXT NOT NULL DEFAULT 'NONE',
                status TEXT NOT NULL DEFAULT 'PENDING',
                failure_reason TEXT,
                app_inventory TEXT,
                related_restore_id TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS restores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                backup_id TEXT NOT NULL,
                package_name TEXT NOT NULL,
                previous_version_code INTEGER NOT NULL,
                previous_version_name TEXT,
                restored_version_code INTEGER NOT NULL,
                restored_version_name TEXT,
                verification_result TEXT NOT NULL DEFAULT 'PENDING',
                installation_result TEXT NOT NULL DEFAULT 'PENDING',
                timestamp_millis INTEGER NOT NULL,
                error_message TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS backup_settings (
                id INTEGER PRIMARY KEY DEFAULT 1,
                auto_backup_enabled INTEGER NOT NULL DEFAULT 0,
                backup_interval_hours INTEGER NOT NULL DEFAULT 24,
                backup_destination TEXT,
                max_backup_count INTEGER NOT NULL DEFAULT 10,
                auto_cleanup_enabled INTEGER NOT NULL DEFAULT 0,
                last_backup_millis INTEGER,
                next_backup_millis INTEGER,
                last_successful_backup_millis INTEGER
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_malware_scans_package ON malware_scans(package_name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_malware_scans_sha ON malware_scans(sha256_hash)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_malware_detections_scan ON malware_detections(scan_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_yara_active ON yara_rule_sets(is_active) WHERE is_active = 1")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_yara_last_good ON yara_rule_sets(is_last_known_good) WHERE is_last_known_good = 1")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_threat_cache_expires ON threat_intelligence_cache(expires_at_millis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_app_history_package ON app_history_events(package_name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_app_history_timestamp ON app_history_events(timestamp_millis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_download_status ON download_tasks(status)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_download_created ON download_tasks(created_at_millis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_update_history_package ON update_history(package_name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_update_history_timestamp ON update_history(timestamp_millis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_backups_backup_id ON backups(backup_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_backups_timestamp ON backups(creation_timestamp_millis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_restores_backup_id ON restores(backup_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_restores_package ON restores(package_name)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS provider_priorities (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                provider_id TEXT NOT NULL,
                priority INTEGER NOT NULL DEFAULT 0,
                enabled INTEGER NOT NULL DEFAULT 1
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS provider_settings (
                id INTEGER PRIMARY KEY DEFAULT 1,
                selection_mode TEXT NOT NULL DEFAULT 'AUTOMATIC',
                default_provider_id TEXT,
                fallback_policy TEXT NOT NULL DEFAULT 'ALLOW_FALLBACK',
                confirmation_policy TEXT NOT NULL DEFAULT 'CONFIRM_ONLY_UNSAFE'
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS provider_operations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                operation_id TEXT NOT NULL,
                provider_id TEXT NOT NULL,
                package_name TEXT NOT NULL,
                operation_type TEXT NOT NULL,
                timestamp_millis INTEGER NOT NULL,
                result TEXT NOT NULL DEFAULT 'success',
                failure_reason TEXT,
                was_fallback INTEGER NOT NULL DEFAULT 0,
                user_selected INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_priorities_provider ON provider_priorities(provider_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_provider ON provider_operations(provider_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_package ON provider_operations(package_name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_timestamp ON provider_operations(timestamp_millis)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS security_scans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                scan_id TEXT NOT NULL,
                package_name TEXT,
                file_path TEXT,
                sha256 TEXT,
                file_size INTEGER NOT NULL,
                risk_level TEXT NOT NULL,
                risk_score INTEGER NOT NULL,
                is_blocked INTEGER NOT NULL DEFAULT 0,
                requires_confirmation INTEGER NOT NULL DEFAULT 0,
                scan_timestamp_millis INTEGER NOT NULL,
                scan_duration_millis INTEGER NOT NULL,
                providers_used TEXT NOT NULL,
                error_message TEXT,
                findings_json TEXT
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS security_policy (
                id INTEGER PRIMARY KEY DEFAULT 1,
                clean TEXT NOT NULL DEFAULT 'ALLOW',
                low TEXT NOT NULL DEFAULT 'WARN',
                medium TEXT NOT NULL DEFAULT 'REQUIRE_CONFIRMATION',
                high TEXT NOT NULL DEFAULT 'BLOCK',
                critical TEXT NOT NULL DEFAULT 'BLOCK',
                unknown TEXT NOT NULL DEFAULT 'REQUIRE_CONFIRMATION',
                scan_failed TEXT NOT NULL DEFAULT 'BLOCK'
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS security_settings (
                id INTEGER PRIMARY KEY DEFAULT 1,
                malware_bazaar_enabled INTEGER NOT NULL DEFAULT 1,
                yara_local_enabled INTEGER NOT NULL DEFAULT 1,
                yaraify_enabled INTEGER NOT NULL DEFAULT 0,
                yaraify_api_key TEXT,
                auto_scan_downloads INTEGER NOT NULL DEFAULT 1,
                auto_scan_updates INTEGER NOT NULL DEFAULT 1,
                auto_scan_backups INTEGER NOT NULL DEFAULT 1,
                scan_on_install INTEGER NOT NULL DEFAULT 1,
                security_policy_json TEXT NOT NULL DEFAULT '{}',
                rule_update_interval_hours INTEGER NOT NULL DEFAULT 24,
                last_rule_update_millis INTEGER
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_scan_id ON security_scans(scan_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_package ON security_scans(package_name)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_timestamp ON security_scans(scan_timestamp_millis)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try { db.execSQL("ALTER TABLE installed_apps ADD COLUMN is_hidden INTEGER NOT NULL DEFAULT 0") } catch (e: Exception) {}
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS update_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        package_name TEXT NOT NULL,
                        app_name TEXT,
                        previous_version_code INTEGER NOT NULL,
                        previous_version_name TEXT,
                        new_version_code INTEGER NOT NULL,
                        new_version_name TEXT,
                        source_id TEXT NOT NULL,
                        source_name TEXT NOT NULL,
                        download_status TEXT NOT NULL DEFAULT 'PENDING',
                        verification_status TEXT NOT NULL DEFAULT 'PENDING',
                        installation_status TEXT NOT NULL DEFAULT 'PENDING',
                        timestamp_millis INTEGER NOT NULL,
                        error_message TEXT,
                        sha256 TEXT,
                        download_task_id TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS update_settings (
                        id INTEGER PRIMARY KEY DEFAULT 1,
                        auto_check_enabled INTEGER NOT NULL DEFAULT 0,
                        check_interval_hours INTEGER NOT NULL DEFAULT 24,
                        check_on_wifi_only INTEGER NOT NULL DEFAULT 1,
                        battery_aware INTEGER NOT NULL DEFAULT 1,
                        last_check_millis INTEGER,
                        next_check_millis INTEGER,
                        last_successful_check_millis INTEGER
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_update_history_package ON update_history(package_name)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_update_history_timestamp ON update_history(timestamp_millis)")
            } catch (e: Exception) {}
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS backups (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        backup_id TEXT NOT NULL,
                        backup_file_name TEXT NOT NULL,
                        backup_type TEXT NOT NULL,
                        destination_uri TEXT,
                        creation_timestamp_millis INTEGER NOT NULL,
                        package_count INTEGER NOT NULL,
                        total_size_bytes INTEGER NOT NULL,
                        integrity_status TEXT NOT NULL DEFAULT 'NOT_VERIFIED',
                        encryption_status TEXT NOT NULL DEFAULT 'NONE',
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        failure_reason TEXT,
                        app_inventory TEXT,
                        related_restore_id TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS restores (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        backup_id TEXT NOT NULL,
                        package_name TEXT NOT NULL,
                        previous_version_code INTEGER NOT NULL,
                        previous_version_name TEXT,
                        restored_version_code INTEGER NOT NULL,
                        restored_version_name TEXT,
                        verification_result TEXT NOT NULL DEFAULT 'PENDING',
                        installation_result TEXT NOT NULL DEFAULT 'PENDING',
                        timestamp_millis INTEGER NOT NULL,
                        error_message TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS backup_settings (
                        id INTEGER PRIMARY KEY DEFAULT 1,
                        auto_backup_enabled INTEGER NOT NULL DEFAULT 0,
                        backup_interval_hours INTEGER NOT NULL DEFAULT 24,
                        backup_destination TEXT,
                        max_backup_count INTEGER NOT NULL DEFAULT 10,
                        auto_cleanup_enabled INTEGER NOT NULL DEFAULT 0,
                        last_backup_millis INTEGER,
                        next_backup_millis INTEGER,
                        last_successful_backup_millis INTEGER
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_backups_backup_id ON backups(backup_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_backups_timestamp ON backups(creation_timestamp_millis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_restores_backup_id ON restores(backup_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_restores_package ON restores(package_name)")
            } catch (e: Exception) {}
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS provider_priorities (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        provider_id TEXT NOT NULL,
                        priority INTEGER NOT NULL DEFAULT 0,
                        enabled INTEGER NOT NULL DEFAULT 1
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS provider_settings (
                        id INTEGER PRIMARY KEY DEFAULT 1,
                        selection_mode TEXT NOT NULL DEFAULT 'AUTOMATIC',
                        default_provider_id TEXT,
                        fallback_policy TEXT NOT NULL DEFAULT 'ALLOW_FALLBACK',
                        confirmation_policy TEXT NOT NULL DEFAULT 'CONFIRM_ONLY_UNSAFE'
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS provider_operations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        operation_id TEXT NOT NULL,
                        provider_id TEXT NOT NULL,
                        package_name TEXT NOT NULL,
                        operation_type TEXT NOT NULL,
                        timestamp_millis INTEGER NOT NULL,
                        result TEXT NOT NULL DEFAULT 'success',
                        failure_reason TEXT,
                        was_fallback INTEGER NOT NULL DEFAULT 0,
                        user_selected INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_priorities_provider ON provider_priorities(provider_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_provider ON provider_operations(provider_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_package ON provider_operations(package_name)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_provider_operations_timestamp ON provider_operations(timestamp_millis)")
            } catch (e: Exception) {}
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS security_scans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        scan_id TEXT NOT NULL,
                        package_name TEXT,
                        file_path TEXT,
                        sha256 TEXT,
                        file_size INTEGER NOT NULL,
                        risk_level TEXT NOT NULL,
                        risk_score INTEGER NOT NULL,
                        is_blocked INTEGER NOT NULL DEFAULT 0,
                        requires_confirmation INTEGER NOT NULL DEFAULT 0,
                        scan_timestamp_millis INTEGER NOT NULL,
                        scan_duration_millis INTEGER NOT NULL,
                        providers_used TEXT NOT NULL,
                        error_message TEXT,
                        findings_json TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS security_policy (
                        id INTEGER PRIMARY KEY DEFAULT 1,
                        clean TEXT NOT NULL DEFAULT 'ALLOW',
                        low TEXT NOT NULL DEFAULT 'WARN',
                        medium TEXT NOT NULL DEFAULT 'REQUIRE_CONFIRMATION',
                        high TEXT NOT NULL DEFAULT 'BLOCK',
                        critical TEXT NOT NULL DEFAULT 'BLOCK',
                        unknown TEXT NOT NULL DEFAULT 'REQUIRE_CONFIRMATION',
                        scan_failed TEXT NOT NULL DEFAULT 'BLOCK'
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS security_settings (
                        id INTEGER PRIMARY KEY DEFAULT 1,
                        malware_bazaar_enabled INTEGER NOT NULL DEFAULT 1,
                        yara_local_enabled INTEGER NOT NULL DEFAULT 1,
                        yaraify_enabled INTEGER NOT NULL DEFAULT 0,
                        yaraify_api_key TEXT,
                        auto_scan_downloads INTEGER NOT NULL DEFAULT 1,
                        auto_scan_updates INTEGER NOT NULL DEFAULT 1,
                        auto_scan_backups INTEGER NOT NULL DEFAULT 1,
                        scan_on_install INTEGER NOT NULL DEFAULT 1,
                        security_policy_json TEXT NOT NULL DEFAULT '{}',
                        rule_update_interval_hours INTEGER NOT NULL DEFAULT 24,
                        last_rule_update_millis INTEGER
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_scan_id ON security_scans(scan_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_package ON security_scans(package_name)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_security_scans_timestamp ON security_scans(scan_timestamp_millis)")
            } catch (e: Exception) {}
        }
    }
}

class UpdateHistoryDaoImpl(private val db: SQLiteDatabase) : UpdateHistoryDao {
    override fun insert(entry: UpdateHistoryEntity): Long {
        return db.insert("update_history", null, cv(entry))
    }
    override fun getAll(): List<UpdateHistoryEntity> {
        val c = db.query("update_history", null, null, null, null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<UpdateHistoryEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getByPackageName(packageName: String): List<UpdateHistoryEntity> {
        val c = db.query("update_history", null, "package_name = ?", arrayOf(packageName), null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<UpdateHistoryEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("update_history", null, null) }

    private fun toEntity(c: android.database.Cursor): UpdateHistoryEntity =
        UpdateHistoryEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("package_name")),
            c.getString(c.getColumnIndexOrThrow("app_name")),
            c.getInt(c.getColumnIndexOrThrow("previous_version_code")),
            c.getString(c.getColumnIndexOrThrow("previous_version_name")),
            c.getInt(c.getColumnIndexOrThrow("new_version_code")),
            c.getString(c.getColumnIndexOrThrow("new_version_name")),
            c.getString(c.getColumnIndexOrThrow("source_id")),
            c.getString(c.getColumnIndexOrThrow("source_name")),
            c.getString(c.getColumnIndexOrThrow("download_status")),
            c.getString(c.getColumnIndexOrThrow("verification_status")),
            c.getString(c.getColumnIndexOrThrow("installation_status")),
            c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
            c.getString(c.getColumnIndexOrThrow("error_message")),
            c.getString(c.getColumnIndexOrThrow("sha256")),
            c.getString(c.getColumnIndexOrThrow("download_task_id")),
        )
}

class UpdateSettingsDaoImpl(private val db: SQLiteDatabase) : UpdateSettingsDao {
    override fun insert(settings: UpdateSettingsEntity): Long {
        return db.insertWithOnConflict("update_settings", null, cv(settings), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getSettings(): UpdateSettingsEntity? {
        val c = db.query("update_settings", null, null, null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun updateSettings(settings: UpdateSettingsEntity): Int {
        return db.update("update_settings", cv(settings), "id = ?", arrayOf(settings.id.toString()))
    }
    override fun deleteAll() { db.delete("update_settings", null, null) }

    private fun toEntity(c: android.database.Cursor): UpdateSettingsEntity =
        UpdateSettingsEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getInt(c.getColumnIndexOrThrow("auto_check_enabled")),
            c.getInt(c.getColumnIndexOrThrow("check_interval_hours")),
            c.getInt(c.getColumnIndexOrThrow("check_on_wifi_only")),
            c.getInt(c.getColumnIndexOrThrow("battery_aware")),
            c.getString(c.getColumnIndexOrThrow("last_check_millis"))?.toLongOrNull(),
            c.getString(c.getColumnIndexOrThrow("next_check_millis"))?.toLongOrNull(),
            c.getString(c.getColumnIndexOrThrow("last_successful_check_millis"))?.toLongOrNull(),
        )
}

private fun cv(e: UpdateHistoryEntity): ContentValues =
    ContentValues().apply {
        put("package_name", e.packageName)
        put("app_name", e.appName)
        put("previous_version_code", e.previousVersionCode)
        put("previous_version_name", e.previousVersionName)
        put("new_version_code", e.newVersionCode)
        put("new_version_name", e.newVersionName)
        put("source_id", e.sourceId)
        put("source_name", e.sourceName)
        put("download_status", e.downloadStatus)
        put("verification_status", e.verificationStatus)
        put("installation_status", e.installationStatus)
        put("timestamp_millis", e.timestampMillis)
        put("error_message", e.errorMessage)
        put("sha256", e.sha256)
        put("download_task_id", e.downloadTaskId)
    }

private fun cv(s: UpdateSettingsEntity): ContentValues =
    ContentValues().apply {
        put("auto_check_enabled", s.autoCheckEnabled)
        put("check_interval_hours", s.checkIntervalHours)
        put("check_on_wifi_only", s.checkOnWifiOnly)
        put("battery_aware", s.batteryAware)
        put("last_check_millis", s.lastCheckMillis?.toString())
        put("next_check_millis", s.nextCheckMillis?.toString())
        put("last_successful_check_millis", s.lastSuccessfulCheckMillis?.toString())
    }

class InstalledAppDaoImpl(private val db: SQLiteDatabase) : InstalledAppDao {
    override fun insert(app: InstalledAppEntity) {
        db.insertWithOnConflict("installed_apps", null, cv(app), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun insertAll(apps: List<InstalledAppEntity>) {
        db.beginTransaction()
        try { apps.forEach { insert(it) }; db.setTransactionSuccessful() } finally { db.endTransaction() }
    }
    override fun deleteAll() { db.delete("installed_apps", null, null) }
    override fun getAll(): List<InstalledAppEntity> {
        val c = db.query("installed_apps", null, null, null, null, null, null)
        return try {
            val r = mutableListOf<InstalledAppEntity>()
            while (c.moveToNext()) {
                r.add(InstalledAppEntity(
                    c.getString(c.getColumnIndexOrThrow("packageName")),
                    c.getInt(c.getColumnIndexOrThrow("versionCode")),
                    c.getString(c.getColumnIndexOrThrow("versionName")),
                    c.getString(c.getColumnIndexOrThrow("appName")),
                    c.getInt(c.getColumnIndexOrThrow("isSystemApp")) != 0,
                    c.getLong(c.getColumnIndexOrThrow("installTimeMillis")),
                    c.getLong(c.getColumnIndexOrThrow("updateTimeMillis")),
                    c.getInt(c.getColumnIndexOrThrow("is_hidden")) != 0,
                ))
            }
            r
        } finally { c.close() }
    }
    override fun getByPackageName(packageName: String): InstalledAppEntity? {
        val c = db.query("installed_apps", null, "packageName = ?", arrayOf(packageName), null, null, null)
        return try {
            if (c.moveToFirst()) InstalledAppEntity(
                c.getString(c.getColumnIndexOrThrow("packageName")),
                c.getInt(c.getColumnIndexOrThrow("versionCode")),
                c.getString(c.getColumnIndexOrThrow("versionName")),
                c.getString(c.getColumnIndexOrThrow("appName")),
                c.getInt(c.getColumnIndexOrThrow("isSystemApp")) != 0,
                c.getLong(c.getColumnIndexOrThrow("installTimeMillis")),
                c.getLong(c.getColumnIndexOrThrow("updateTimeMillis")),
                c.getInt(c.getColumnIndexOrThrow("is_hidden")) != 0,
            ) else null
        } finally { c.close() }
    }
    override fun setHidden(packageName: String, hidden: Boolean) {
        val cv = ContentValues().apply { put("is_hidden", if (hidden) 1 else 0) }
        db.update("installed_apps", cv, "packageName = ?", arrayOf(packageName))
    }
    override fun updateVersion(packageName: String, code: Int, name: String?, time: Long) {
        val cv = ContentValues().apply {
            put("versionCode", code)
            put("versionName", name)
            put("updateTimeMillis", time)
        }
        db.update("installed_apps", cv, "packageName = ?", arrayOf(packageName))
    }
}

class InstallationHistoryDaoImpl(private val db: SQLiteDatabase) : InstallationHistoryDao {
    override fun insert(outcome: InstallationHistoryEntity) {
        db.insert("installation_history", null, cv(outcome))
    }
    override fun getAll(): List<InstallationHistoryEntity> {
        val c = db.query("installation_history", null, null, null, null, null, "completed_at_millis DESC")
        return try {
            val r = mutableListOf<InstallationHistoryEntity>()
            while (c.moveToNext()) {
                r.add(InstallationHistoryEntity(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("package_name")),
                    c.getString(c.getColumnIndexOrThrow("provider_id")),
                    c.getInt(c.getColumnIndexOrThrow("succeeded")) != 0,
                    c.getInt(c.getColumnIndexOrThrow("cancelled")) != 0,
                    c.getString(c.getColumnIndexOrThrow("error_message")),
                    c.getLong(c.getColumnIndexOrThrow("completed_at_millis")),
                    c.getString(c.getColumnIndexOrThrow("source_uri")),
                ))
            }
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("installation_history", null, null) }
}

class MalwareScanDaoImpl(private val db: SQLiteDatabase) : MalwareScanDao {
    override fun insert(scan: MalwareScanEntity): Long {
        return db.insert("malware_scans", null, cv(scan))
    }
    override fun insertAll(detections: List<MalwareDetectionEntity>) {
        db.beginTransaction()
        try { detections.forEach { db.insert("malware_detections", null, cv(it)) }; db.setTransactionSuccessful() } finally { db.endTransaction() }
    }
    override fun getScansForPackage(packageName: String): List<MalwareScanEntity> {
        val c = db.query("malware_scans", null, "package_name = ?", arrayOf(packageName), null, null, "scan_timestamp_millis DESC")
        return try {
            val r = mutableListOf<MalwareScanEntity>()
            while (c.moveToNext()) r.add(toScan(c))
            r
        } finally { c.close() }
    }
    override fun getRecent(limit: Int): List<MalwareScanEntity> {
        val c = db.query("malware_scans", null, null, null, null, null, "scan_timestamp_millis DESC", limit.toString())
        return try {
            val r = mutableListOf<MalwareScanEntity>()
            while (c.moveToNext()) r.add(toScan(c))
            r
        } finally { c.close() }
    }
    override fun getDetectionsForScan(scanId: Int): List<MalwareDetectionEntity> {
        val c = db.query("malware_detections", null, "scan_id = ?", arrayOf(scanId.toString()), null, null, null)
        return try {
            val r = mutableListOf<MalwareDetectionEntity>()
            while (c.moveToNext()) {
                r.add(MalwareDetectionEntity(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getInt(c.getColumnIndexOrThrow("scan_id")),
                    c.getString(c.getColumnIndexOrThrow("source")),
                    c.getString(c.getColumnIndexOrThrow("severity")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getString(c.getColumnIndexOrThrow("description")),
                    c.getString(c.getColumnIndexOrThrow("rule_id")),
                    c.getLong(c.getColumnIndexOrThrow("detection_timestamp_millis")),
                ))
            }
            r
        } finally { c.close() }
    }
    override fun saveScanWithDetections(scan: MalwareScanEntity, detections: List<MalwareDetectionEntity>) {
        val scanId = insert(scan)
        db.beginTransaction()
        try {
            detections.forEach { db.insert("malware_detections", null, cv(it.copy(scanId = scanId.toInt()))) }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    private fun toScan(c: android.database.Cursor): MalwareScanEntity =
        MalwareScanEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("package_name")),
            c.getString(c.getColumnIndexOrThrow("sha256_hash")),
            c.getLong(c.getColumnIndexOrThrow("scan_timestamp_millis")),
            c.getInt(c.getColumnIndexOrThrow("is_blocked")) != 0,
            c.getInt(c.getColumnIndexOrThrow("requires_confirmation")) != 0,
            c.getInt(c.getColumnIndexOrThrow("critical_count")),
            c.getInt(c.getColumnIndexOrThrow("high_count")),
            c.getInt(c.getColumnIndexOrThrow("medium_count")),
            c.getInt(c.getColumnIndexOrThrow("low_count")),
            c.getInt(c.getColumnIndexOrThrow("info_count")),
            c.getString(c.getColumnIndexOrThrow("report_json")),
        )
}

class YaraRuleSetDaoImpl(private val db: SQLiteDatabase) : YaraRuleSetDao {
    override fun insert(ruleset: YaraRuleSetEntity) {
        db.insertWithOnConflict("yara_rule_sets", null, cv(ruleset), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getActive(): YaraRuleSetEntity? {
        val c = db.query("yara_rule_sets", null, "is_active = 1", null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun getLastKnownGood(): YaraRuleSetEntity? {
        val c = db.query("yara_rule_sets", null, "is_last_known_good = 1", null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun getAll(): List<YaraRuleSetEntity> {
        val c = db.query("yara_rule_sets", null, null, null, null, null, "created_at_millis DESC")
        return try {
            val r = mutableListOf<YaraRuleSetEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deactivateAll() {
        val cv = ContentValues().apply { put("is_active", 0) }
        db.update("yara_rule_sets", cv, null, null)
    }
    override fun activate(id: String) {
        val cv = ContentValues().apply { put("is_active", 1) }
        db.update("yara_rule_sets", cv, "id = ?", arrayOf(id))
    }

    private fun toEntity(c: android.database.Cursor): YaraRuleSetEntity =
        YaraRuleSetEntity(
            c.getString(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("name")),
            c.getString(c.getColumnIndexOrThrow("version")),
            c.getString(c.getColumnIndexOrThrow("sha256_algorithm")),
            c.getString(c.getColumnIndexOrThrow("sha256_value")),
            c.getString(c.getColumnIndexOrThrow("compiled_checksum")),
            c.getInt(c.getColumnIndexOrThrow("is_last_known_good")) != 0,
            c.getInt(c.getColumnIndexOrThrow("is_active")) != 0,
            c.getLong(c.getColumnIndexOrThrow("created_at_millis")),
            c.getString(c.getColumnIndexOrThrow("source_url")),
        )
}

class ThreatIntelligenceDaoImpl(private val db: SQLiteDatabase) : ThreatIntelligenceDao {
    override fun insert(cache: ThreatIntelligenceCacheEntity) {
        db.insertWithOnConflict("threat_intelligence_cache", null, cv(cache), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getValid(algo: String, hash: String, now: Long): ThreatIntelligenceCacheEntity? {
        val c = db.query("threat_intelligence_cache", null, "hash_algorithm = ? AND hash_value = ? AND expires_at_millis > ?",
            arrayOf(algo, hash, now.toString()), null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun deleteExpired(now: Long) {
        db.delete("threat_intelligence_cache", "expires_at_millis <= ?", arrayOf(now.toString()))
    }
    override fun deleteAll() { db.delete("threat_intelligence_cache", null, null) }

    private fun toEntity(c: android.database.Cursor): ThreatIntelligenceCacheEntity =
        ThreatIntelligenceCacheEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("hash_algorithm")),
            c.getString(c.getColumnIndexOrThrow("hash_value")),
            c.getString(c.getColumnIndexOrThrow("provider")),
            c.getString(c.getColumnIndexOrThrow("response_json")),
            c.getLong(c.getColumnIndexOrThrow("cached_at_millis")),
            c.getLong(c.getColumnIndexOrThrow("expires_at_millis")),
        )
}

class AppHistoryEventDaoImpl(private val db: SQLiteDatabase) : AppHistoryEventDao {
    override fun insert(event: AppHistoryEventEntity) {
        db.insert("app_history_events", null, cv(event))
    }

    override fun getAll(): List<AppHistoryEventEntity> {
        val c = db.query("app_history_events", null, null, null, null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<AppHistoryEventEntity>()
            while (c.moveToNext()) {
                r.add(AppHistoryEventEntity(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("package_name")),
                    c.getString(c.getColumnIndexOrThrow("package_label")),
                    c.getString(c.getColumnIndexOrThrow("event_type")),
                    c.getString(c.getColumnIndexOrThrow("details")),
                    c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                ))
            }
            r
        } finally { c.close() }
    }

    override fun getByPackageName(packageName: String): List<AppHistoryEventEntity> {
        val c = db.query("app_history_events", null, "package_name = ?", arrayOf(packageName), null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<AppHistoryEventEntity>()
            while (c.moveToNext()) {
                r.add(AppHistoryEventEntity(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("package_name")),
                    c.getString(c.getColumnIndexOrThrow("package_label")),
                    c.getString(c.getColumnIndexOrThrow("event_type")),
                    c.getString(c.getColumnIndexOrThrow("details")),
                    c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                ))
            }
            r
        } finally { c.close() }
    }

    override fun deleteAll() { db.delete("app_history_events", null, null) }
}

class DownloadDaoImpl(private val db: SQLiteDatabase) : DownloadDao {
    override fun insert(task: DownloadTaskEntity) {
        db.insert("download_tasks", null, cv(task))
    }

    override fun update(task: DownloadTaskEntity) {
        db.update("download_tasks", cv(task), "id = ?", arrayOf(task.id))
    }

    override fun delete(downloadId: String) {
        db.delete("download_tasks", "id = ?", arrayOf(downloadId))
    }

    override fun getById(downloadId: String): DownloadTaskEntity? {
        val c = db.query("download_tasks", null, "id = ?", arrayOf(downloadId), null, null, null)
        return try {
            if (c.moveToFirst()) toEntity(c) else null
        } finally { c.close() }
    }

    override fun getAll(): List<DownloadTaskEntity> {
        val c = db.query("download_tasks", null, null, null, null, null, "created_at_millis DESC")
        return try {
            val r = mutableListOf<DownloadTaskEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }

    override fun getByStatus(status: String): List<DownloadTaskEntity> {
        val c = db.query("download_tasks", null, "status = ?", arrayOf(status), null, null, "created_at_millis DESC")
        return try {
            val r = mutableListOf<DownloadTaskEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }

    override fun deleteAll() { db.delete("download_tasks", null, null) }

    private fun toEntity(c: android.database.Cursor): DownloadTaskEntity =
        DownloadTaskEntity(
            c.getString(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("url")),
            c.getString(c.getColumnIndexOrThrow("file_name")),
            c.getString(c.getColumnIndexOrThrow("destination")),
            c.getString(c.getColumnIndexOrThrow("mime_type")),
            c.getLong(c.getColumnIndexOrThrow("total_bytes")),
            c.getLong(c.getColumnIndexOrThrow("downloaded_bytes")),
            c.getInt(c.getColumnIndexOrThrow("progress_percent")),
            c.getLong(c.getColumnIndexOrThrow("download_speed")),
            c.getLong(c.getColumnIndexOrThrow("estimated_remaining_seconds")),
            c.getLong(c.getColumnIndexOrThrow("created_at_millis")),
            c.getLong(c.getColumnIndexOrThrow("completed_at_millis")),
            c.getString(c.getColumnIndexOrThrow("status")),
            c.getString(c.getColumnIndexOrThrow("error_message")),
            c.getInt(c.getColumnIndexOrThrow("http_status")),
            c.getString(c.getColumnIndexOrThrow("etag")),
            c.getString(c.getColumnIndexOrThrow("last_modified")),
            c.getString(c.getColumnIndexOrThrow("expected_sha256")),
            c.getString(c.getColumnIndexOrThrow("actual_sha256")),
            c.getLong(c.getColumnIndexOrThrow("resume_offset")),
            c.getInt(c.getColumnIndexOrThrow("retry_count")),
            c.getInt(c.getColumnIndexOrThrow("max_retries")),
        )
}

private fun cv(app: InstalledAppEntity): ContentValues =
    ContentValues().apply {
        put("packageName", app.packageName)
        put("versionCode", app.versionCode)
        put("versionName", app.versionName)
        put("appName", app.appName)
        put("isSystemApp", if (app.isSystemApp) 1 else 0)
        put("installTimeMillis", app.installTimeMillis)
        put("updateTimeMillis", app.updateTimeMillis)
        put("is_hidden", if (app.isHidden) 1 else 0)
    }

private fun cv(outcome: InstallationHistoryEntity): ContentValues =
    ContentValues().apply {
        put("package_name", outcome.packageName)
        put("provider_id", outcome.providerId)
        put("succeeded", if (outcome.succeeded) 1 else 0)
        put("cancelled", if (outcome.cancelled) 1 else 0)
        put("error_message", outcome.errorMessage)
        put("completed_at_millis", outcome.completedAtMillis)
        put("source_uri", outcome.sourceUri)
    }

private fun cv(scan: MalwareScanEntity): ContentValues =
    ContentValues().apply {
        put("package_name", scan.packageName)
        put("sha256_hash", scan.sha256Hash)
        put("scan_timestamp_millis", scan.scanTimestampMillis)
        put("is_blocked", if (scan.isBlocked) 1 else 0)
        put("requires_confirmation", if (scan.requiresConfirmation) 1 else 0)
        put("critical_count", scan.criticalCount)
        put("high_count", scan.highCount)
        put("medium_count", scan.mediumCount)
        put("low_count", scan.lowCount)
        put("info_count", scan.infoCount)
        put("report_json", scan.reportJson)
    }

private fun cv(d: MalwareDetectionEntity): ContentValues =
    ContentValues().apply {
        put("scan_id", d.scanId)
        put("source", d.source)
        put("severity", d.severity)
        put("title", d.title)
        put("description", d.description)
        put("rule_id", d.ruleId)
        put("detection_timestamp_millis", d.detectionTimestampMillis)
    }

private fun cv(r: YaraRuleSetEntity): ContentValues =
    ContentValues().apply {
        put("id", r.id)
        put("name", r.name)
        put("version", r.version)
        put("sha256_algorithm", r.sha256Algorithm)
        put("sha256_value", r.sha256Value)
        put("compiled_checksum", r.compiledChecksum)
        put("is_last_known_good", if (r.isLastKnownGood) 1 else 0)
        put("is_active", if (r.isActive) 1 else 0)
        put("created_at_millis", r.createdAtMillis)
        put("source_url", r.sourceUrl)
    }

private fun cv(t: ThreatIntelligenceCacheEntity): ContentValues =
    ContentValues().apply {
        put("hash_algorithm", t.hashAlgorithm)
        put("hash_value", t.hashValue)
        put("provider", t.provider)
        put("response_json", t.responseJson)
        put("cached_at_millis", t.cachedAtMillis)
        put("expires_at_millis", t.expiresAtMillis)
    }

private fun cv(e: AppHistoryEventEntity): ContentValues =
    ContentValues().apply {
        put("package_name", e.packageName)
        put("package_label", e.packageLabel)
        put("event_type", e.eventType)
        put("details", e.details)
        put("timestamp_millis", e.timestampMillis)
    }

private fun cv(task: DownloadTaskEntity): ContentValues =
    ContentValues().apply {
        put("id", task.id)
        put("url", task.url)
        put("file_name", task.fileName)
        put("destination", task.destination)
        put("mime_type", task.mimeType ?: "")
        put("total_bytes", task.totalBytes)
        put("downloaded_bytes", task.downloadedBytes)
        put("progress_percent", task.progressPercent)
        put("download_speed", task.downloadSpeed ?: 0L)
        put("estimated_remaining_seconds", task.estimatedRemainingSeconds ?: 0L)
        put("created_at_millis", task.createdAtMillis)
        put("completed_at_millis", task.completedAtMillis)
        put("status", task.status)
        put("error_message", task.errorMessage ?: "")
        put("http_status", task.httpStatus ?: 0)
        put("etag", task.etag ?: "")
        put("last_modified", task.lastModified ?: "")
        put("expected_sha256", task.expectedSha256 ?: "")
        put("actual_sha256", task.actualSha256 ?: "")
        put("resume_offset", task.resumeOffset)
        put("retry_count", task.retryCount)
        put("max_retries", task.maxRetries)
    }

class BackupDaoImpl(private val db: SQLiteDatabase) : BackupDao {
    override fun insert(entry: BackupEntity): Long {
        return db.insert("backups", null, cv(entry))
    }
    override fun getAll(): List<BackupEntity> {
        val c = db.query("backups", null, null, null, null, null, "creation_timestamp_millis DESC")
        return try {
            val r = mutableListOf<BackupEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getById(backupId: String): BackupEntity? {
        val c = db.query("backups", null, "backup_id = ?", arrayOf(backupId), null, null, null)
        return try {
            if (c.moveToFirst()) toEntity(c) else null
        } finally { c.close() }
    }
    override fun deleteById(backupId: String): Int {
        return db.delete("backups", "backup_id = ?", arrayOf(backupId))
    }
    override fun deleteAll() { db.delete("backups", null, null) }

    private fun toEntity(c: android.database.Cursor): BackupEntity =
        BackupEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("backup_id")),
            c.getString(c.getColumnIndexOrThrow("backup_file_name")),
            c.getString(c.getColumnIndexOrThrow("backup_type")),
            c.getString(c.getColumnIndexOrThrow("destination_uri")),
            c.getLong(c.getColumnIndexOrThrow("creation_timestamp_millis")),
            c.getInt(c.getColumnIndexOrThrow("package_count")),
            c.getLong(c.getColumnIndexOrThrow("total_size_bytes")),
            c.getString(c.getColumnIndexOrThrow("integrity_status")),
            c.getString(c.getColumnIndexOrThrow("encryption_status")),
            c.getString(c.getColumnIndexOrThrow("status")),
            c.getString(c.getColumnIndexOrThrow("failure_reason")),
            c.getString(c.getColumnIndexOrThrow("app_inventory")),
            c.getString(c.getColumnIndexOrThrow("related_restore_id")),
        )
}

class RestoreDaoImpl(private val db: SQLiteDatabase) : RestoreDao {
    override fun insert(entry: RestoreEntity): Long {
        return db.insert("restores", null, cv(entry))
    }
    override fun getAll(): List<RestoreEntity> {
        val c = db.query("restores", null, null, null, null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<RestoreEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getByPackageName(packageName: String): List<RestoreEntity> {
        val c = db.query("restores", null, "package_name = ?", arrayOf(packageName), null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<RestoreEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("restores", null, null) }

    private fun toEntity(c: android.database.Cursor): RestoreEntity =
        RestoreEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("backup_id")),
            c.getString(c.getColumnIndexOrThrow("package_name")),
            c.getInt(c.getColumnIndexOrThrow("previous_version_code")),
            c.getString(c.getColumnIndexOrThrow("previous_version_name")),
            c.getInt(c.getColumnIndexOrThrow("restored_version_code")),
            c.getString(c.getColumnIndexOrThrow("restored_version_name")),
            c.getString(c.getColumnIndexOrThrow("verification_result")),
            c.getString(c.getColumnIndexOrThrow("installation_result")),
            c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
            c.getString(c.getColumnIndexOrThrow("error_message")),
        )
}

class BackupSettingsDaoImpl(private val db: SQLiteDatabase) : BackupSettingsDao {
    override fun insert(settings: BackupSettingsEntity): Long {
        return db.insertWithOnConflict("backup_settings", null, cv(settings), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getSettings(): BackupSettingsEntity? {
        val c = db.query("backup_settings", null, null, null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun updateSettings(settings: BackupSettingsEntity): Int {
        return db.update("backup_settings", cv(settings), "id = ?", arrayOf(settings.id.toString()))
    }
    override fun deleteAll() { db.delete("backup_settings", null, null) }

    private fun toEntity(c: android.database.Cursor): BackupSettingsEntity =
        BackupSettingsEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getInt(c.getColumnIndexOrThrow("auto_backup_enabled")),
            c.getInt(c.getColumnIndexOrThrow("backup_interval_hours")),
            c.getString(c.getColumnIndexOrThrow("backup_destination")),
            c.getInt(c.getColumnIndexOrThrow("max_backup_count")),
            c.getInt(c.getColumnIndexOrThrow("auto_cleanup_enabled")),
            c.getString(c.getColumnIndexOrThrow("last_backup_millis"))?.toLongOrNull(),
            c.getString(c.getColumnIndexOrThrow("next_backup_millis"))?.toLongOrNull(),
            c.getString(c.getColumnIndexOrThrow("last_successful_backup_millis"))?.toLongOrNull(),
        )
}

private fun cv(e: BackupEntity): ContentValues =
    ContentValues().apply {
        put("backup_id", e.backupId)
        put("backup_file_name", e.backupFileName)
        put("backup_type", e.backupType)
        put("destination_uri", e.destinationUri)
        put("creation_timestamp_millis", e.creationTimestampMillis)
        put("package_count", e.packageCount)
        put("total_size_bytes", e.totalSizeBytes)
        put("integrity_status", e.integrityStatus)
        put("encryption_status", e.encryptionStatus)
        put("status", e.status)
        put("failure_reason", e.failureReason)
        put("app_inventory", e.appInventory)
        put("related_restore_id", e.relatedRestoreId)
    }

private fun cv(e: RestoreEntity): ContentValues =
    ContentValues().apply {
        put("backup_id", e.backupId)
        put("package_name", e.packageName)
        put("previous_version_code", e.previousVersionCode)
        put("previous_version_name", e.previousVersionName)
        put("restored_version_code", e.restoredVersionCode)
        put("restored_version_name", e.restoredVersionName)
        put("verification_result", e.verificationResult)
        put("installation_result", e.installationResult)
        put("timestamp_millis", e.timestampMillis)
        put("error_message", e.errorMessage)
    }

private fun cv(s: BackupSettingsEntity): ContentValues =
    ContentValues().apply {
        put("auto_backup_enabled", s.autoBackupEnabled)
        put("backup_interval_hours", s.backupIntervalHours)
        put("backup_destination", s.backupDestination)
        put("max_backup_count", s.maxBackupCount)
        put("auto_cleanup_enabled", s.autoCleanupEnabled)
        put("last_backup_millis", s.lastBackupMillis?.toString())
        put("next_backup_millis", s.nextBackupMillis?.toString())
        put("last_successful_backup_millis", s.lastSuccessfulBackupMillis?.toString())
    }

class ProviderPriorityDaoImpl(private val db: SQLiteDatabase) : ProviderPriorityDao {
    override fun insert(priority: ProviderPriorityEntity): Long {
        return db.insert("provider_priorities", null, cv(priority))
    }
    override fun getAll(): List<ProviderPriorityEntity> {
        val c = db.query("provider_priorities", null, null, null, null, null, "priority ASC")
        return try {
            val r = mutableListOf<ProviderPriorityEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("provider_priorities", null, null) }
    override fun update(priority: ProviderPriorityEntity): Int {
        return db.update("provider_priorities", cv(priority), "id = ?", arrayOf(priority.id.toString()))
    }

    private fun toEntity(c: android.database.Cursor): ProviderPriorityEntity =
        ProviderPriorityEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("provider_id")),
            c.getInt(c.getColumnIndexOrThrow("priority")),
            c.getInt(c.getColumnIndexOrThrow("enabled")),
        )
}

class ProviderSettingsDaoImpl(private val db: SQLiteDatabase) : ProviderSettingsDao {
    override fun insert(settings: ProviderSettingsEntity): Long {
        return db.insertWithOnConflict("provider_settings", null, cv(settings), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getSettings(): ProviderSettingsEntity? {
        val c = db.query("provider_settings", null, null, null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun updateSettings(settings: ProviderSettingsEntity): Int {
        return db.update("provider_settings", cv(settings), "id = ?", arrayOf(settings.id.toString()))
    }
    override fun deleteAll() { db.delete("provider_settings", null, null) }

    private fun toEntity(c: android.database.Cursor): ProviderSettingsEntity =
        ProviderSettingsEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("selection_mode")),
            c.getString(c.getColumnIndexOrThrow("default_provider_id")),
            c.getString(c.getColumnIndexOrThrow("fallback_policy")),
            c.getString(c.getColumnIndexOrThrow("confirmation_policy")),
        )
}

class ProviderOperationDaoImpl(private val db: SQLiteDatabase) : ProviderOperationDao {
    override fun insert(record: ProviderOperationEntity): Long {
        return db.insert("provider_operations", null, cv(record))
    }
    override fun getAll(): List<ProviderOperationEntity> {
        val c = db.query("provider_operations", null, null, null, null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<ProviderOperationEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getByProviderId(providerId: String): List<ProviderOperationEntity> {
        val c = db.query("provider_operations", null, "provider_id = ?", arrayOf(providerId), null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<ProviderOperationEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getByPackageName(packageName: String): List<ProviderOperationEntity> {
        val c = db.query("provider_operations", null, "package_name = ?", arrayOf(packageName), null, null, "timestamp_millis DESC")
        return try {
            val r = mutableListOf<ProviderOperationEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("provider_operations", null, null) }

    private fun toEntity(c: android.database.Cursor): ProviderOperationEntity =
        ProviderOperationEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("operation_id")),
            c.getString(c.getColumnIndexOrThrow("provider_id")),
            c.getString(c.getColumnIndexOrThrow("package_name")),
            c.getString(c.getColumnIndexOrThrow("operation_type")),
            c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
            c.getString(c.getColumnIndexOrThrow("result")),
            c.getString(c.getColumnIndexOrThrow("failure_reason")),
            c.getInt(c.getColumnIndexOrThrow("was_fallback")),
            c.getInt(c.getColumnIndexOrThrow("user_selected")),
        )
}

private fun cv(p: ProviderPriorityEntity): ContentValues =
    ContentValues().apply {
        put("provider_id", p.providerId)
        put("priority", p.priority)
        put("enabled", p.enabled.toInt())
    }

private fun cv(s: ProviderSettingsEntity): ContentValues =
    ContentValues().apply {
        put("selection_mode", s.selectionMode)
        put("default_provider_id", s.defaultProviderId)
        put("fallback_policy", s.fallbackPolicy)
        put("confirmation_policy", s.confirmationPolicy)
    }

private fun cv(r: ProviderOperationEntity): ContentValues =
    ContentValues().apply {
        put("operation_id", r.operationId)
        put("provider_id", r.providerId)
        put("package_name", r.packageName)
        put("operation_type", r.operationType)
        put("timestamp_millis", r.timestampMillis)
        put("result", r.result)
        put("failure_reason", r.failureReason)
        put("was_fallback", r.wasFallback.toInt())
        put("user_selected", r.userSelected.toInt())
    }

class SecurityScanDaoImpl(private val db: SQLiteDatabase) : SecurityScanDao {
    override fun insert(scan: SecurityScanEntity): Long {
        return db.insert("security_scans", null, cv(scan))
    }
    override fun getAll(): List<SecurityScanEntity> {
        val c = db.query("security_scans", null, null, null, null, null, "scan_timestamp_millis DESC")
        return try {
            val r = mutableListOf<SecurityScanEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun getByPackageName(packageName: String): List<SecurityScanEntity> {
        val c = db.query("security_scans", null, "package_name = ?", arrayOf(packageName), null, null, "scan_timestamp_millis DESC")
        return try {
            val r = mutableListOf<SecurityScanEntity>()
            while (c.moveToNext()) r.add(toEntity(c))
            r
        } finally { c.close() }
    }
    override fun deleteAll() { db.delete("security_scans", null, null) }

    private fun toEntity(c: android.database.Cursor): SecurityScanEntity =
        SecurityScanEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("scan_id")),
            c.getString(c.getColumnIndexOrThrow("package_name")),
            c.getString(c.getColumnIndexOrThrow("file_path")),
            c.getString(c.getColumnIndexOrThrow("sha256")),
            c.getLong(c.getColumnIndexOrThrow("file_size")),
            c.getString(c.getColumnIndexOrThrow("risk_level")),
            c.getInt(c.getColumnIndexOrThrow("risk_score")),
            c.getInt(c.getColumnIndexOrThrow("is_blocked")),
            c.getInt(c.getColumnIndexOrThrow("requires_confirmation")),
            c.getLong(c.getColumnIndexOrThrow("scan_timestamp_millis")),
            c.getLong(c.getColumnIndexOrThrow("scan_duration_millis")),
            c.getString(c.getColumnIndexOrThrow("providers_used")),
            c.getString(c.getColumnIndexOrThrow("error_message")),
            c.getString(c.getColumnIndexOrThrow("findings_json")),
        )
}

class SecurityPolicyDaoImpl(private val db: SQLiteDatabase) : SecurityPolicyDao {
    override fun insert(policy: SecurityPolicyEntity): Long {
        return db.insertWithOnConflict("security_policy", null, cv(policy), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getPolicy(): SecurityPolicyEntity? {
        val c = db.query("security_policy", null, null, null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun updatePolicy(policy: SecurityPolicyEntity): Int {
        return db.update("security_policy", cv(policy), "id = ?", arrayOf(policy.id.toString()))
    }
    override fun deleteAll() { db.delete("security_policy", null, null) }

    private fun toEntity(c: android.database.Cursor): SecurityPolicyEntity =
        SecurityPolicyEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("clean")),
            c.getString(c.getColumnIndexOrThrow("low")),
            c.getString(c.getColumnIndexOrThrow("medium")),
            c.getString(c.getColumnIndexOrThrow("high")),
            c.getString(c.getColumnIndexOrThrow("critical")),
            c.getString(c.getColumnIndexOrThrow("unknown")),
            c.getString(c.getColumnIndexOrThrow("scan_failed")),
        )
}

class SecuritySettingsDaoImpl(private val db: SQLiteDatabase) : SecuritySettingsDao {
    override fun insert(settings: SecuritySettingsEntity): Long {
        return db.insertWithOnConflict("security_settings", null, cv(settings), SQLiteDatabase.CONFLICT_REPLACE)
    }
    override fun getSettings(): SecuritySettingsEntity? {
        val c = db.query("security_settings", null, null, null, null, null, null, "1")
        return try { if (c.moveToFirst()) toEntity(c) else null } finally { c.close() }
    }
    override fun updateSettings(settings: SecuritySettingsEntity): Int {
        return db.update("security_settings", cv(settings), "id = ?", arrayOf(settings.id.toString()))
    }
    override fun deleteAll() { db.delete("security_settings", null, null) }

    private fun toEntity(c: android.database.Cursor): SecuritySettingsEntity =
        SecuritySettingsEntity(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getInt(c.getColumnIndexOrThrow("malware_bazaar_enabled")),
            c.getInt(c.getColumnIndexOrThrow("yara_local_enabled")),
            c.getInt(c.getColumnIndexOrThrow("yaraify_enabled")),
            c.getString(c.getColumnIndexOrThrow("yaraify_api_key")),
            c.getInt(c.getColumnIndexOrThrow("auto_scan_downloads")),
            c.getInt(c.getColumnIndexOrThrow("auto_scan_updates")),
            c.getInt(c.getColumnIndexOrThrow("auto_scan_backups")),
            c.getInt(c.getColumnIndexOrThrow("scan_on_install")),
            c.getString(c.getColumnIndexOrThrow("security_policy_json")),
            c.getInt(c.getColumnIndexOrThrow("rule_update_interval_hours")),
            c.getString(c.getColumnIndexOrThrow("last_rule_update_millis"))?.toLongOrNull(),
        )
}

private fun cv(s: SecurityScanEntity): ContentValues =
    ContentValues().apply {
        put("scan_id", s.scanId)
        put("package_name", s.packageName)
        put("file_path", s.filePath)
        put("sha256", s.sha256)
        put("file_size", s.fileSize)
        put("risk_level", s.riskLevel)
        put("risk_score", s.riskScore)
        put("is_blocked", s.isBlocked.toInt())
        put("requires_confirmation", s.requiresConfirmation.toInt())
        put("scan_timestamp_millis", s.scanTimestampMillis)
        put("scan_duration_millis", s.scanDurationMillis)
        put("providers_used", s.providersUsed)
        put("error_message", s.errorMessage)
        put("findings_json", s.findingsJson)
    }

private fun cv(p: SecurityPolicyEntity): ContentValues =
    ContentValues().apply {
        put("clean", p.clean)
        put("low", p.low)
        put("medium", p.medium)
        put("high", p.high)
        put("critical", p.critical)
        put("unknown", p.unknown)
        put("scan_failed", p.scanFailed)
    }

private fun cv(s: SecuritySettingsEntity): ContentValues =
    ContentValues().apply {
        put("malware_bazaar_enabled", s.malwareBazaarEnabled)
        put("yara_local_enabled", s.yaraLocalEnabled)
        put("yaraify_enabled", s.yaraifyEnabled)
        put("yaraify_api_key", s.yaraifyApiKey)
        put("auto_scan_downloads", s.autoScanDownloads)
        put("auto_scan_updates", s.autoScanUpdates)
        put("auto_scan_backups", s.autoScanBackups)
        put("scan_on_install", s.scanOnInstall)
        put("security_policy_json", s.securityPolicyJson)
        put("rule_update_interval_hours", s.ruleUpdateIntervalHours)
        put("last_rule_update_millis", s.lastRuleUpdateMillis)
    }
