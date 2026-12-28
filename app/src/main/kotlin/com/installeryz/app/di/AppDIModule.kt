package com.installeryz.app.di

import org.koin.dsl.module

/** Application-level DI module combining all module definitions. */
val AppDIModule = module {
    // Core DI module is inlined below to avoid Koin include() import issues
    single { com.installeryz.core.database.AppDatabase.getDatabase(get()) }
    single { com.installeryz.core.datastore.InstallerDataStore(get()) }

    factory { get<com.installeryz.core.database.AppDatabase>().installedAppDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().installationHistoryDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().malwareScanDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().yaraRuleSetDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().threatIntelligenceDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().appHistoryEventDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().downloadDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().updateHistoryDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().updateSettingsDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().backupDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().restoreDao() }
    factory { get<com.installeryz.core.database.AppDatabase>().backupSettingsDao() }

    // Security
    single { com.installeryz.core.security.ArchiveInspectorImpl(get()) as com.installeryz.core.security.ArchiveInspector }
    single { com.installeryz.core.security.SignatureVerifierImpl(get()) as com.installeryz.core.security.SignatureVerifier }
    single { com.installeryz.core.security.PermissionAnalyzerImpl(get()) as com.installeryz.core.security.PermissionAnalyzer }
    single { com.installeryz.core.security.CompatibilityCheckerImpl(get()) as com.installeryz.core.security.CompatibilityChecker }
    single { com.installeryz.core.security.ThreatAggregatorImpl() as com.installeryz.core.security.ThreatAggregator }
    single { com.installeryz.core.security.SecurityAnalyzerImpl(get()) as com.installeryz.core.security.SecurityAnalyzer }

    // Package resolution
    single { com.installeryz.pkg.resolution.PackageResolver(get()) as com.installeryz.core.domain.PackageResolver }
    single { com.installeryz.pkg.analysis.ApkAnalyzer(get()) }

    // Providers
    single { com.installeryz.provider.nativeprovider.NativeProvider(get()) }
    single { com.installeryz.provider.manager.ProviderManager(get()) }

    // Engine
    single {
        com.installeryz.installer.engine.InstallerEngine(
            context = get(),
            packageResolver = get(),
            securityAnalyzer = get(),
            signatureVerifier = get(),
            threatAggregator = get(),
            providerManager = get(),
            database = get(),
        ) as com.installeryz.core.domain.Installer
    }

    // AppManager
    single { com.installeryz.feature.appmanager.InstalledAppRepositoryImpl(get()) }
    single { com.installeryz.feature.appmanager.AppLauncherImpl(get()) }
    single { com.installeryz.feature.appmanager.ApkExporterImpl(get()) }
    single { com.installeryz.feature.appmanager.InstalledAppSearcherImpl(get()) }
    single {
        com.installeryz.feature.appmanager.AppActionServiceImpl(get(), get(), get())
    }

    // AppHistoryRepository
    single {
        com.installeryz.core.database.AppHistoryEventRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().appHistoryEventDao())
    }

    // Download Manager
    single {
        com.installeryz.core.database.DownloadRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().downloadDao())
    }
    single {
        com.installeryz.pkg.downloading.DownloaderImpl(get(), get())
    }

    // Update Manager
    single {
        com.installeryz.core.domain.UpdateDetectorImpl(
            context = get(),
            installedAppRepository = get(),
            updateSources = get<com.installeryz.feature.updates.UpdateSourceProvider>().getEnabledSources(),
        )
    }
    single {
        com.installeryz.core.domain.UpdateVerifierImpl(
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
        com.installeryz.feature.updates.UpdateScheduler(
            context = get(),
            updateManager = get(),
        )
    }
    single {
        com.installeryz.core.domain.UpdateManagerImpl(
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
        com.installeryz.core.database.UpdateHistoryRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().updateHistoryDao())
    }
    single {
        com.installeryz.core.database.UpdateSettingsRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().updateSettingsDao())
    }
    single {
        com.installeryz.feature.updates.UpdateSourceProvider(get())
    }
    single {
        com.installeryz.feature.updates.UpdateRepositoryImpl(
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
        com.installeryz.feature.backup.BackupEngineImpl(get())
    }
    single {
        com.installeryz.feature.backup.RestoreEngineImpl(get())
    }
    single {
        com.installeryz.feature.backup.BackupSchedulerImpl(get())
    }
    single {
        com.installeryz.core.database.BackupHistoryRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().backupDao())
    }
    single {
        com.installeryz.core.database.RestoreHistoryRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().restoreDao())
    }
    single {
        com.installeryz.core.database.BackupSettingsRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().backupSettingsDao())
    }
    single {
        com.installeryz.feature.backup.BackupManagerImpl(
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
        com.installeryz.feature.securitycenter.MalwareBazaarClient()
    }
    single {
        com.installeryz.core.domain.RiskAssessmentEngineImpl() as com.installeryz.core.domain.RiskAssessmentEngine
    }
    single {
        com.installeryz.feature.securitycenter.YaraRuleManagerImpl()
    }
    single {
        com.installeryz.feature.securitycenter.SecurityCenterManagerImpl(
            context = get(),
            securityAnalyzer = get(),
            riskAssessmentEngine = get(),
            malwareIntelligenceProvider = get(),
            yaraRuleManager = get(),
            securityPolicyRepository = com.installeryz.core.database.SecurityPolicyRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().securityPolicyDao()),
            securitySettingsRepository = com.installeryz.core.database.SecuritySettingsRepositoryImpl(get<com.installeryz.core.database.AppDatabase>().securitySettingsDao()),
        )
    }
}
