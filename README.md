# InstallerYZ

InstallerYZ is a full Android Package Manager application for Android (API 28+), built with Kotlin and Jetpack Compose.

## Project Identity

- **Name:** InstallerYZ
- **Abbreviation:** IYZ
- **Platform:** Android
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Minimum Android Version:** API 28 (Android 9)
- **License:** GPL-3.0-or-later

## Capabilities

### Application Management
- Application installation via Android PackageInstaller API
- Application discovery and management
- Application updates
- Application uninstallation

### Package Management
- APK and package-set backup and restore
- Download management
- Repository management
- Malware detection and security analysis
- Hybrid installation provider management

### Hybrid Installation Providers

| Provider | Type | Description |
|----------|------|-------------|
| Native | Mandatory | Android PackageInstaller.Session - baseline provider |
| ADB | Optional | Requires authorized ADB session |
| Shizuku | Optional | Uses Shizuku APIs with authorization |
| Dhizuku | Optional | Uses Device Owner capabilities |

Provider selection considers actual availability, authorization, supported capabilities, user preference, and operation requirements. No provider promises universal silent installation.

### Security Engine

- Source validation
- HTTPS preference
- Redirect validation
- Archive inspection
- ZIP traversal protection
- ZIP bomb protection
- SHA-256 verification
- APK signature verification
- Permission analysis
- SDK and ABI compatibility
- Repository verification
- Provider security
- Security reports

### Malware Detection (Hybrid)

1. **MalwareBazaar hash lookup** - Hash-based lookup, never embeds API secrets
2. **Local YARA scanning** - Native libyara through JNI (arm64-v8a, x86_64)
3. **Optional YARAify cloud scanning** - Disabled by default, requires explicit consent

### Supported Android ABIs

InstallerYZ supports all four Android ABIs:

| ABI | Architecture |
|-----|-------------|
| arm64-v8a | ARM 64-bit |
| armeabi-v7a | ARM 32-bit |
| x86 | Intel 32-bit |
| x86_64 | Intel 64-bit |

## Build Artifacts

### Debug Artifacts
- `InstallerYZ-universal-debug.apk` - Universal APK (all ABIs)
- `InstallerYZ-arm64-v8a-debug.apk` - ARM64 only
- `InstallerYZ-armeabi-v7a-debug.apk` - ARM32 only
- `InstallerYZ-x86-debug.apk` - x86 32-bit only
- `InstallerYZ-x86_64-debug.apk` - x86 64-bit only

### Release Artifacts
- `InstallerYZ-universal-release.apk` - Universal APK (all ABIs)
- `InstallerYZ-arm64-v8a-release.apk` - ARM64 only
- `InstallerYZ-armeabi-v7a-release.apk` - ARM32 only
- `InstallerYZ-x86-release.apk` - x86 32-bit only
- `InstallerYZ-x86_64-release.apk` - x86 64-bit only

## Building

### Prerequisites

- JDK 21
- Android SDK (API 35)
- Android NDK 27
- Gradle 8.10

### Debug Build

```bash
export JAVA_HOME=/path/to/jdk-21
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug
```

### Release Build

```bash
./gradlew assembleRelease \
  -PreleaseStoreFile=/path/to/release.keystore \
  -PreleaseStorePassword=your_store_password \
  -PreleaseKeyAlias=your_key_alias \
  -PreleaseKeyPassword=your_key_password
```

### Testing

```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Security

InstallerYZ implements IYZ-SEC-001 v1.1.0 security architecture:
- No API secrets embedded in the APK
- User APKs never automatically uploaded
- YARAify file uploads require explicit informed consent
- CRITICAL findings block installation
- HIGH findings require explicit confirmation
- No scan result guarantees malware-free status

## Documentation

- [Architecture](docs/architecture.md)
- [Build Instructions](docs/build.md)
- [Testing Instructions](docs/testing.md)
- [API Documentation](docs/api.md)
- [Signing Configuration](docs/signing.md)
- [Security Policy](SECURITY.md)
- [Contributing](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Changelog](CHANGELOG.md)

## License

GPL-3.0-or-later. See LICENSE for the complete license text.

## Current Limitations

This is an active development project. Some features are partially implemented:
- APK parsing, archive inspection, and signature verification are implemented
- Download manager is partially wired
- YARA native library is scaffolded (libyara integration pending)
- MalwareBazaar/YARAify cloud lookups not yet wired
- Backup/Restore, Updates, Repository Manager partially implemented
