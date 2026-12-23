# Changelog

All notable changes to InstallerYZ will be documented in this file.

## [1.0.0] - 2026-12-21

### Added
- Initial project structure with modular Clean Architecture (24 Gradle modules)
- Core modules: models, common, domain, database (Room), datastore, network, security, YARA native JNI
- Installer modules: engine, provider API, provider manager, native provider (PackageInstaller), ADB provider, Shizuku provider, Dhizuku provider
- Package modules: resolution, downloading, storage, analysis, bundle processing
- Feature modules: home, installation, app manager, downloads, updates, backup, repositories, security center, settings
- Hybrid Installation Engine with provider selection based on availability, authorization, capabilities, and user preference
- Native Provider using Android PackageInstaller.Session
- Launcher visibility control via activity-alias strategy
- Installation confirmation, progress, and result dialogs per IYZ-UX-001
- Catppuccin Mocha-inspired UI theme with design tokens
- Room database with migrations: installed apps, installation history, malware scans/detections, YARA rulesets, threat intelligence cache
- DataStore preferences: YARAify consent, launcher visibility, preferred provider, auto-updates
- YARA native JNI scaffold (arm64-v8a, x86_64) via CMake and NDK
- Main navigation: Home, Apps, Downloads, Security, Settings

### Limitations
- APK parsing, archive inspection, signature verification, permission analysis scaffolded
- ADB/Shizuku/Dhizuku install paths not yet wired to external tools/services
- Download manager scaffolded — OkHttp queue not yet connected
- YARA native library scaffolded — libyara integration pending
- MalwareBazaar/YARAify cloud lookups not yet wired
- Backup/Restore, Updates, Repository Manager scaffolded

## [Unreleased]

### Planned
- Real APK/AAB parsing with bundletool integration
- Full ADB/Shizuku/Dhizuku provider wiring
- Download queue with resume/retry and checksum verification
- libyara integration for YARA scanning
- MalwareBazaar hash lookup and optional YARAify cloud scanning
- Backup and Restore feature
- Updates feature
- Repository Manager feature
- Comprehensive test suite (unit, integration, UI, accessibility)
