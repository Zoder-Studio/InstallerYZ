# InstallerYZ - API Documentation

## Core Domain Contracts

### PackageResolver
Resolves a package source into a `PackageAnalysis`.
```kotlin
interface PackageResolver {
    suspend fun resolve(source: PackageSource): Result<PackageAnalysis>
}
```

### SecurityAnalyzer
Performs security analysis on a package.
```kotlin
interface SecurityAnalyzer {
    suspend fun analyze(analysis: PackageAnalysis): Result<SecurityReport>
}
```

### Installer
Installs a package through the hybrid engine.
```kotlin
interface Installer {
    suspend fun install(source: PackageSource): Result<InstallationOutcome>
}
```

### InstalledAppRepository
Queries installed applications.
```kotlin
interface InstalledAppRepository {
    suspend fun getInstalledApps(): Result<List<InstalledApp>>
    suspend fun getAppDetails(packageName: String): Result<InstalledApp>
}
```

### ProviderManager
Selects and manages installation providers.
```kotlin
interface ProviderManager {
    suspend fun listProviders(): Result<List<ProviderInfo>>
    suspend fun selectProvider(capabilities: Set<ProviderCapability>): Result<ProviderInfo>
}
```

## Security Engine

### ThreatAggregator
Aggregates security findings into a report.
```kotlin
interface ThreatAggregator {
    fun aggregate(findings: List<SecurityFinding>): SecurityReport
}
```

**Rules:**
- CRITICAL findings → `isBlocked = true`, installation blocked
- HIGH findings → `requiresConfirmation = true`, user confirmation required
- No majority voting to declare safe
- Preserves individual source findings

### YaraNative
Native YARA scanning via JNI.
```kotlin
class YaraNative {
    suspend fun scanFile(filePath: String, compiledRulesPath: String, timeoutSeconds: Int): Result<YaraScanResult>
    suspend fun compileRuleset(rulesPath: String, outCompiledPath: String): Result<Unit>
    fun cancel()
}
```

## Database Schema

### Entities

| Table | Key Columns |
|-------|------------|
| installed_apps | packageName (PK), versionCode, versionName, isHidden |
| installation_history | id (PK), packageName, providerId, succeeded, cancelled |
| malware_scans | id (PK), packageName, sha256Hash, isBlocked, reportJson |
| malware_detections | id (PK), scanId (FK), source, severity, title, ruleId |
| yara_rule_sets | id (PK), name, version, sha256, isActive, isLastKnownGood |
| threat_intelligence_cache | id (PK), hashAlgorithm, hashValue, provider, expiresAtMillis |

## Installation Flow

1. **Resolve**: PackageResolver analyzes the source file
2. **Verify**: SignatureVerifier checks APK signature
3. **Analyze**: SecurityAnalyzer runs archive inspection, permission analysis, compatibility check
4. **Aggregate**: ThreatAggregator produces SecurityReport
5. **Block/Confirm**: CRITICAL blocks, HIGH requires confirmation
6. **Select Provider**: ProviderManager picks best available provider
7. **Install**: Provider installs via Android API (never silent bypass)
8. **Record**: InstallationHistoryRepository records outcome

## Provider Selection Priority

Providers are selected based on:
1. Actual availability
2. Authorization status
3. Supported capabilities
4. User preference (DataStore)
5. Operation requirements

## Security Constraints

- CRITICAL findings block installation across ALL providers
- Signature mismatch cannot be overridden by fallback
- Corrupted packages cannot be installed
- Android policy restrictions are always respected
- User cancellation is always honored
- No provider promises universal silent installation
