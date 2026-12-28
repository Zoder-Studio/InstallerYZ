package com.installeryz.app.di

import android.content.Context
import com.installeryz.core.database.AppDatabase
import com.installeryz.core.datastore.InstallerDataStore
import com.installeryz.core.domain.Installer
import com.installeryz.core.domain.PackageResolver
import com.installeryz.core.domain.RiskAssessmentEngine
import com.installeryz.core.domain.SecurityAnalyzer
import com.installeryz.core.domain.UpdateDetectorImpl
import com.installeryz.core.domain.UpdateManagerImpl
import com.installeryz.core.domain.UpdateVerifierImpl
import com.installeryz.core.security.ArchiveInspectorImpl
import com.installeryz.core.security.CompatibilityCheckerImpl
import com.installeryz.core.security.PermissionAnalyzerImpl
import com.installeryz.core.security.SignatureVerifierImpl
import com.installeryz.core.security.SecurityAnalyzerImpl
import com.installeryz.core.security.ThreatAggregatorImpl
import com.installeryz.core.security.ArchiveInspector
import com.installeryz.core.security.SignatureVerifier
import com.installeryz.core.security.PermissionAnalyzer
import com.installeryz.core.security.CompatibilityChecker
import com.installeryz.core.security.ThreatAggregator
import com.installeryz.feature.backup.BackupEngineImpl
import com.installeryz.feature.backup.BackupManagerImpl
import com.installeryz.feature.backup.BackupSchedulerImpl
import com.installeryz.feature.backup.RestoreEngineImpl
import com.installeryz.feature.securitycenter.MalwareBazaarClient
import com.installeryz.core.domain.RiskAssessmentEngineImpl
import com.installeryz.feature.securitycenter.SecurityCenterManagerImpl
import com.installeryz.feature.securitycenter.YaraRuleManagerImpl
import com.installeryz.feature.updates.UpdateRepositoryImpl
import com.installeryz.feature.updates.UpdateScheduler
import com.installeryz.feature.updates.UpdateSourceProvider
import com.installeryz.installer.engine.InstallerEngine
import com.installeryz.package.analysis.ApkAnalyzer
import com.installeryz.feature.appmanager.InstalledAppRepositoryImpl
import com.installeryz.feature.appmanager.AppLauncherImpl
import com.installeryz.feature.appmanager.ApkExporterImpl
import com.installeryz.feature.appmanager.InstalledAppSearcherImpl
import com.installeryz.feature.appmanager.AppActionServiceImpl
import com.installeryz.provider.manager.ProviderManager
import com.installeryz.provider.nativeprovider.NativeProvider
import org.koin.dsl.module
import org.koin.dsl.include

/** DI module for core infrastructure dependencies. */
val CoreDIModule = module {

    single { AppDatabase.getDatabase(get()) }
    single { InstallerDataStore(get()) }

    factory { get<AppDatabase>().installedAppDao() }
    factory { get<AppDatabase>().installationHistoryDao() }
    factory { get<AppDatabase>().malwareScanDao() }
    factory { get<AppDatabase>().yaraRuleSetDao() }
    factory { get<AppDatabase>().threatIntelligenceDao() }
    factory { get<AppDatabase>().appHistoryEventDao() }
    factory { get<AppDatabase>().downloadDao() }
    factory { get<AppDatabase>().updateHistoryDao() }
    factory { get<AppDatabase>().updateSettingsDao() }
    factory { get<AppDatabase>().backupDao() }
    factory { get<AppDatabase>().restoreDao() }
    factory { get<AppDatabase>().backupSettingsDao() }

    // Security
    single { ArchiveInspectorImpl(get()) as ArchiveInspector }
    single { SignatureVerifierImpl(get()) as SignatureVerifier }
    single { PermissionAnalyzerImpl(get()) as PermissionAnalyzer }
    single { CompatibilityCheckerImpl(get()) as CompatibilityChecker }
    single { ThreatAggregatorImpl() as ThreatAggregator }
    single { SecurityAnalyzerImpl(get()) as SecurityAnalyzer }

    // Package resolution
    single { com.installeryz.package.resolution.PackageResolver(get()) as PackageResolver }
    single { ApkAnalyzer(get()) }

    // Providers
    single { NativeProvider(get()) }
    single { ProviderManager(get()) }

    // Engine
    single {
        InstallerEngine(
            context = get(),
            packageResolver = get(),
            securityAnalyzer = get(),
            signatureVerifier = get(),
            threatAggregator = get(),
            providerManager = get(),
            database = get(),
        ) as Installer
    }

    // AppManager
    single { InstalledAppRepositoryImpl(get()) }
    single { AppLauncherImpl(get()) }
    single { ApkExporterImpl(get()) }
    single { InstalledAppSearcherImpl(get()) }
    single {
        AppActionServiceImpl(get(), get(), get())
    }

    // AppHistoryRepository
    single {
        com.installeryz.core.database.AppHistoryEventRepositoryImpl(get<AppDatabase>().appHistoryEventDao())
    }

    // Download Manager
    single {
        com.installeryz.core.database.DownloadRepositoryImpl(get<AppDatabase>().downloadDao())
    }
    single {
        com.installeryz.pkg.downloading.DownloaderImpl(get(), get())
    }

    // Update Manager
    single {
        UpdateDetectorImpl(
            context = get(),
            installedAppRepository = get(),
            updateSources = get<UpdateSourceProvider>().getEnabledSources(),
        )
    }
    single {
        UpdateVerifierImpl(
            context = get(),
            packageResolver = get(),
            securityAnalyzer = get(),
        )
    }
    single {
        com.installeryz.core.domain.SmartUpdateRecommenderImpl(
            updateDetector = get(),
        )
    }
    single {
        UpdateScheduler(
            context = get(),
            updateManager = get(),
        )
    }
    single {
        UpdateManagerImpl(
            context = get(),
            updateDetector = get(),
            updateVerifier = get(),
            smartRecommender = get(),
            downloadManager = get(),
            installer = get(),
            updateHistoryRepository = get(),
            updateSettingsRepository = get(),
        )
    }
    single {
        com.installeryz.core.database.UpdateHistoryRepositoryImpl(get<AppDatabase>().updateHistoryDao())
    }
    single {
        com.installeryz.core.database.UpdateSettingsRepositoryImpl(get<AppDatabase>().updateSettingsDao())
    }
    single {
        UpdateSourceProvider(get())
    }
    single {
        UpdateRepositoryImpl(
            context = get(),
            updateDetector = get(),
            updateVerifier = get(),
            smartRecommender = get(),
            downloadManager = get(),
            installer = get(),
            updateHistoryRepository = get(),
            updateSettingsRepository = get(),
            updateScheduler = get(),
        )
    }

    // Backup Manager
    single {
        BackupEngineImpl(get())
    }
    single {
        RestoreEngineImpl(get())
    }
    single {
        BackupSchedulerImpl(get())
    }
    single {
        com.installeryz.core.database.BackupHistoryRepositoryImpl(get<AppDatabase>().backupDao())
    }
    single {
        com.installeryz.core.database.RestoreHistoryRepositoryImpl(get<AppDatabase>().restoreDao())
    }
    single {
        com.installeryz.core.database.BackupSettingsRepositoryImpl(get<AppDatabase>().backupSettingsDao())
    }
    single {
        BackupManagerImpl(
            context = get(),
            backupEngine = get(),
            restoreEngine = get(),
            backupScheduler = get(),
            backupHistoryRepository = get(),
            restoreHistoryRepository = get(),
            backupSettingsRepository = get(),
        )
    }

    // Security Center
    single {
        MalwareBazaarClient()
    }
    single {
        RiskAssessmentEngineImpl() as RiskAssessmentEngine
    }
    single {
        YaraRuleManagerImpl()
    }
    single {
        SecurityCenterManagerImpl(
            context = get(),
            securityAnalyzer = get(),
            riskAssessmentEngine = get(),
            malwareIntelligenceProvider = get(),
            yaraRuleManager = get(),
            securityPolicyRepository = com.installeryz.core.database.SecurityPolicyRepositoryImpl(get<AppDatabase>().securityPolicyDao()),
            securitySettingsRepository = com.installeryz.core.database.SecuritySettingsRepositoryImpl(get<AppDatabase>().securitySettingsDao()),
        )
    }
}
