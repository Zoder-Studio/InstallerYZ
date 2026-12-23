# InstallerYZ ABI Support

InstallerYZ supports all four Android ABIs:

| ABI | Architecture | Description |
|-----|-------------|-------------|
| arm64-v8a | ARM 64-bit | 64-bit ARM (most modern Android devices) |
| armeabi-v7a | ARM 32-bit | 32-bit ARM (older devices) |
| x86 | Intel 32-bit | 32-bit Intel (some emulators, older tablets) |
| x86_64 | Intel 64-bit | 64-bit Intel (modern emulators, some tablets) |

## ABI Concepts

InstallerYZ clearly distinguishes four ABI-related concepts:

1. **Device Supported ABIs** - ABIs the Android device can run (`Build.SUPPORTED_ABIS`)
2. **Application Native ABIs** - ABIs the application's native libraries were compiled for
3. **APK Packaged ABIs** - ABIs included in the APK package
4. **Native Library Availability** - Whether specific native libraries are present for the device's ABI

## Build Configuration

All modules are configured to build for all four ABIs:

```kotlin
ndk {
    abiFilters.add("arm64-v8a")
    abiFilters.add("armeabi-v7a")
    abiFilters.add("x86")
    abiFilters.add("x86_64")
}
```

The `splits` block in `app/build.gradle.kts` enables both universal and ABI-specific APK builds:

```kotlin
splits {
    abi {
        enable true
        reset()
        include "arm64-v8a", "armeabi-v7a", "x86", "x86_64"
        universalApk true
    }
}
```

## Artifact Naming

### Debug
- `InstallerYZ-universal-debug.apk`
- `InstallerYZ-arm64-v8a-debug.apk`
- `InstallerYZ-armeabi-v7a-debug.apk`
- `InstallerYZ-x86-debug.apk`
- `InstallerYZ-x86_64-debug.apk`

### Release
- `InstallerYZ-universal-release.apk`
- `InstallerYZ-arm64-v8a-release.apk`
- `InstallerYZ-armeabi-v7a-release.apk`
- `InstallerYZ-x86-release.apk`
- `InstallerYZ-x86_64-release.apk`

## ABI Verification

The build system verifies:
- Universal APK contains all four ABI variants
- ABI-specific APKs contain only their respective ABI libraries
- ELF architecture matches declared ABI
- JNI libraries load correctly

## Native Libraries

The YARA native engine (`libinstalleryz_yara.so`) is compiled for all four ABIs using the Android NDK toolchain with CMake.
