# InstallerYZ Signing Configuration

InstallerYZ uses two distinct signing identities:

## 1. Debug Signing Key

Used for debug builds and CI testing artifacts.

- **Keystore:** `debug.keystore` (in project root)
- **Alias:** `androiddebugkey`
- **Store password:** `android`
- **Key password:** `android`

This key is committed to the repository for convenience in local development and CI debugging builds. It must **never** be used for production releases.

## 2. Release Signing Key

Used for production release APKs and future application updates.

The release keystore must be generated separately and kept secure:

```bash
keytool -genkeypair -v -keystore release.keystore -alias releasekey -keyalg RSA -keysize 2048 -validity 10000
```

The release keystore must:
- Never be committed to the repository
- Never be regenerated during routine CI builds
- Be retained securely for all future production updates
- Use a distinct alias and password from the debug key

## GitHub Actions Secrets

Configure the following secrets in your GitHub repository settings:

| Secret | Description |
|--------|-------------|
| `IYZ_RELEASE_KEYSTORE_BASE64` | Base64-encoded release keystore file |
| `IYZ_RELEASE_STORE_PASSWORD` | Release keystore password |
| `IYZ_RELEASE_KEY_ALIAS` | Release key alias |
| `IYZ_RELEASE_KEY_PASSWORD` | Release key password |

## Local Builds

### Debug Build

```bash
./gradlew assembleDebug
```

The debug build uses the bundled `debug.keystore` automatically.

### Release Build (Local)

```bash
./gradlew assembleRelease \
  -PreleaseStoreFile=/path/to/release.keystore \
  -PreleaseStorePassword=your_store_password \
  -PreleaseKeyAlias=your_key_alias \
  -PreleaseKeyPassword=your_key_password
```

### Encoding Keystore for GitHub Secrets

```bash
base64 -w 0 release.keystore
```

Copy the output to the `IYZ_RELEASE_KEYSTORE_BASE64` GitHub secret.

## Signing Verification

Verify APK signatures:

```bash
# Debug APK
apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk

# Release APK
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

## Security Rules

- **Never** use the debug key for production releases
- **Never** commit release keystore or passwords to the repository
- **Never** silently generate a replacement release key
- **Never** expose release credentials in pull requests from forks
- If release credentials are missing, CI builds fail safely with an actionable error message
