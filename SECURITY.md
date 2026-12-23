# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.0.x   | :white_check_mark: |
| < 1.0   | :x:                |

## Reporting a Vulnerability

InstallerYZ is a package manager application with security-sensitive
responsibilities. We take security seriously.

If you discover a security vulnerability, please report it responsibly:

1. Do **not** create a public GitHub issue for the vulnerability.
2. Email the maintainers with a detailed description of the issue,
   steps to reproduce, and potential impact.
3. Allow reasonable time for investigation and a fix before public
   disclosure.

## Security Architecture

InstallerYZ implements the following security controls:

- **Source validation** — HTTPS preferred; redirect validation.
- **Archive inspection** — ZIP traversal and ZIP bomb protection.
- **SHA-256 verification** — Package integrity verification.
- **APK signature verification** — Certificate fingerprint checks.
- **Permission analysis** — Dangerous and signature permission reporting.
- **SDK and ABI compatibility** — Compatibility reporting before install.
- **Malware detection** — Hybrid: MalwareBazaar hash lookup, local YARA
  scanning (native JNI), optional YARAify cloud scanning.
- **Threat aggregation** — CRITICAL findings block installation; HIGH
  findings require explicit confirmation. No majority voting to declare
  safety. No scan result guarantees malware-free.

## Provider Security

- Installation providers never bypass Android security restrictions.
- Signature mismatch, corrupted packages, security rejections, Android
  policy restrictions, and user cancellation cannot be overridden via
  provider fallback.
- CRITICAL findings block installation across all providers.
- No provider promises universal silent installation.

## Privacy

- No API secrets are embedded in the APK.
- User APKs are never automatically uploaded to cloud services.
- YARAify file uploads require explicit informed user consent.
- MalwareBazaar lookups distinguish NOT_FOUND from verified safe.

## Disclosure Policy

We will acknowledge receipt of your report within 5 business days and
provide an estimated timeline for resolution. Public disclosure will be
coordinated with the reporter.
