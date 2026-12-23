# InstallerYZ - Testing Guide

## Test Strategy

InstallerYZ implements a comprehensive testing strategy across all layers:

1. **Unit Tests** — Pure Kotlin logic, domain contracts, data models
2. **Integration Tests** — Cross-module interactions
3. **Repository Tests** — Room database operations
4. **Database Tests** — Migrations, entities, DAOs
5. **Provider Tests** — Each installation provider
6. **Security Tests** — YARA, MalwareBazaar, threat aggregation
7. **Native YARA Tests** — JNI boundary, scan results
8. **UI Tests** — All screens with Compose Test
9. **Accessibility Tests** — Content descriptions, contrast, navigation

## Running Tests

### Unit Tests (JVM)

```bash
export JAVA_HOME=/path/to/jdk-21
export PATH=$JAVA_HOME/bin:$PATH
./gradlew test
```

### Instrumented Tests (Android device/emulator)

```bash
./gradlew connectedAndroidTest
```

### All Tests

```bash
./gradlew check
```

## Test Coverage Requirements

The following scenarios must be tested per specification:

| Category | Test Cases |
|----------|-----------|
| Valid APK files | Parse, analyze, verify signature |
| Invalid APK files | Reject malformed APKs |
| Corrupted APK files | Detect corruption, block installation |
| Signature mismatch | Block installation, report error |
| Split APK packages | Multi-package install via native provider |
| Unsupported package formats | Reject with clear error |
| Provider unavailability | Graceful fallback, error reporting |
| Provider authorization failure | Report authorization required |
| Installation cancellation | Honor cancellation, clean state |
| MalwareBazaar lookup errors | Handle network errors, NOT_FOUND vs safe |
| YARA match | Detect threats, block CRITICAL |
| YARA no-match | Allow installation (with caveats) |
| Invalid YARA rules | Report compilation error |
| Ruleset integrity failure | Rollback to last-known-good |
| Ruleset rollback | Restore previous ruleset |
| YARAify consent handling | Require explicit consent before upload |
| Conflicting threat results | Preserve individual findings, CRITICAL blocks |
| Database migration | Schema v1→v2 additive migration |
| Launcher visibility restoration | Hide/show via activity-alias |

## Test Structure

```
core/models/src/test/           # Data model tests
core/domain/src/test/           # Domain contract tests
core/database/src/test/         # Database tests
core/security/src/test/         # Security contract tests
core/yara/src/test/             # YARA native tests
installer/engine/src/test/      # Engine tests
installer/provider/*/src/test/  # Provider tests
app/src/androidTest/            # UI tests
```

## Writing Tests

- Use JUnit 4 (`org.junit.Test`, `org.junit.Assert.*`) for JVM unit tests
- Use AndroidX Test + Espresso for instrumented UI tests
- Use Robolectric for Android-agnostic unit tests where needed
- Mock providers using MockK or similar
- Never mock security-critical paths — test real implementations
- Each test must verify actual behavior, not simulate it

## Security Test Requirements

Security tests must verify:
- CRITICAL findings always block installation (no fallback override)
- HIGH findings require explicit user confirmation
- No scan result can guarantee malware-free status
- Threat aggregation preserves individual source findings
- YARA scan timeouts and cancellation work correctly
- Ruleset integrity validation and rollback
- MalwareBazaar NOT_FOUND is distinguished from verified safe
- YARAify uploads require explicit user consent

## Current Test Status

Unit tests created for:
- `core/models` — Result types, PackageFormat, ThreatSeverity, SecurityFinding, SecurityReport
- `core/domain` — EntityId, AppVersion, OsCompatibility, PackageSource, InstallationOutcome, InstalledApp, LauncherVisibility
- `core/security` — SignatureVerificationResult, PermissionAnalysis, ArchiveInspectionResult, CompatibilityResult, ThreatAggregator, MalwareBazaarResponse, YaraRuleSet, YaraScanResult
- `core/yara` — YaraScanResult match/no-match/timeout/cancelled, YaraRuleSet active/inactive
- `installer/engine` — SecurityRejectionException, ProviderUnavailableException, InstallationOutcome

Test modules: `core/models`, `core/domain`, `core/security`, `core/yara`, `installer/engine`

**Note:** Unit tests require JUnit 4 on the test classpath. KAPT-based tests (Room database) cannot run in this Termux environment due to missing `libm.so.6` for Gradle's native platform library — requires x86_64 build machine.
