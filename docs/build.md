# Build Instructions

## Prerequisites

- **JDK 21** (recommended) or JDK 17
- **Gradle 8.10** (wrapper included)
- **Android SDK** with:
  - compileSdk 35
  - build-tools 35.0.0
  - Android NDK 27.0.12077973
  - CMake 3.22.1
- **Android device or emulator** with API 28+

## Environment Setup

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
export PATH=$JAVA_HOME/bin:$PATH
export ANDROID_NDK_HOME=$ANDROID_HOME/ndk/27.0.12077973
export ANDROID_SDK_ROOT=$ANDROID_HOME
```

## Building

### Debug Build

```bash
./gradlew assembleDebug
```

### Release Build

```bash
./gradlew assembleRelease
```

> Note: Release builds require a signing configuration. Add your signing keystore to `app/` and configure `signingConfigs` in `app/build.gradle.kts`.

## Project Structure

```
InstallerYZ/
├── app/                          # Application module (composition root)
├── core/
│   ├── models/                   # Platform-independent data models
│   ├── common/                   # Common utilities
│   ├── domain/                   # Domain contracts (use case interfaces)
│   ├── database/                 # Room/SQLite database
│   ├── datastore/                # DataStore preferences
│   ├── network/                  # OkHttp client
│   ├── security/                 # Security contracts & implementations
│   └── yara/                     # YARA native JNI wrapper
├── feature/                      # Feature modules
│   ├── home/
│   ├── installation/
│   ├── appmanager/
│   ├── downloads/
│   ├── updates/
│   ├── backup/
│   ├── repositories/
│   ├── securitycenter/
│   └── settings/
├── installer/                    # Installation engine & providers
│   ├── engine/
│   ├── provider:api/
│   ├── provider:manager/
│   ├── provider:nativeprovider/
│   ├── provider:adb/
│   ├── provider:shizuku/
│   └── provider:dhizuku/
├── pkg/                          # Package modules
│   ├── resolution/
│   ├── downloading/
│   ├── storage/
│   ├── analysis/
│   └── bundle/
├── gradle/
│   ├── wrapper/
│   └── libs.versions.toml        # Version catalog
├── build.gradle.kts              # Root build script
├── settings.gradle.kts           # Module declarations
├── gradle.properties             # Gradle properties
└── docs/                         # Architecture documentation
```

## Native YARA Build

The YARA native library is built using CMake and the Android NDK:

```bash
./gradlew :core:yara:externalNativeBuildDebug
```

Supports `arm64-v8a` and `x86_64` ABIs.

## Testing

### Unit Tests

```bash
./gradlew test
```

### Instrumented Tests

```bash
./gradlew connectedAndroidTest
```

### All Tests

```bash
./gradlew check
```

## Dependencies

All dependencies are managed via Gradle Version Catalog (`gradle/libs.versions.toml`). Key libraries:

- Kotlin 1.9.24
- Android Gradle Plugin 8.5.2
- Jetpack Compose 2024.10.01 BOM
- Room 2.6.1
- DataStore 1.1.1
- WorkManager 2.10.0
- OkHttp 4.12.0

## Troubleshooting

### AAPT2 Architecture Mismatch

On ARM64 Android (Termux), the AAPT2 binary from build-tools 35.0.0 is x86_64 and may not run. Use an x86_64 build machine for APK packaging, or use build-tools with ARM64 AAPT2.

### Kotlin Metadata Version Mismatch

If you encounter Kotlin metadata version errors, the `-Xskip-metadata-version-check` compiler argument is already configured in all module build scripts.

### Room KAPT Issues

Ensure `kapt` plugin is applied in `core/database/build.gradle.kts` and Room compiler is in dependencies.
