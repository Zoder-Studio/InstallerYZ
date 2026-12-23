# InstallerYZ Architecture

## Overview

InstallerYZ implements a modular Clean Architecture with feature-based
organization. The codebase is divided into Core, Feature, Installer, and
Package modules.

## Module Dependency Rules

- UI must not directly call installation providers.
- Domain must not depend on database implementations.
- Provider implementations must not depend on each other.
- Package modules must not depend on feature modules.
- Android-free models must remain Android-independent.
- App module is the composition root.

## Module List

### Core Modules

| Module | Responsibility | Dependencies |
|--------|---------------|--------------|
| core:models | Platform-independent data models | kotlinx-coroutines, kotlinx-serialization |
| core:common | Common utilities, screen states, service locator | core:models |
| core:domain | Domain contracts (use case interfaces) | core:models, core:common |
| core:database | Room/SQLite entities, DAOs, database, repositories | core:domain, core:models |
| core:datastore | DataStore preferences | core:models, core:common |
| core:network | OkHttp client, URL policy | core:models, core:common |
| core:security | Security contracts (signature, permissions, archive, compat, aggregation) | core:models |
| core:yara | YARA native JNI wrapper, CMake native build | core:models, core:security |

### Feature Modules

| Module | Responsibility |
|--------|---------------|
| feature:home | Home screen |
| feature:installation | Installation flows, dialogs |
| feature:appmanager | Installed app discovery, details, export |
| feature:downloads | Download management |
| feature:updates | Update checking |
| feature:backup | Backup and Restore |
| feature:repositories | Repository management |
| feature:securitycenter | Security center UI |
| feature:settings | Settings |

### Installer Modules

| Module | Responsibility |
|--------|---------------|
| installer:engine | Installation engine orchestration |
| installer:provider:api | Provider contracts |
| installer:provider:manager | Provider selection and diagnostics |
| installer:provider:nativeprovider | Android PackageInstaller provider |
| installer:provider:adb | ADB provider |
| installer:provider:shizuku | Shizuku provider |
| installer:provider:dhizuku | Dhizuku provider |

### Package Modules

| Module | Responsibility |
|--------|---------------|
| pkg:resolution | Source resolution |
| pkg:downloading | Downloading |
| pkg:storage | Storage |
| pkg:analysis | Package analysis |
| pkg:bundle | Bundle processing (bundletool) |

## Hybrid Installation Engine

The engine orchestrates: resolve → analyze → integrity/security checks → provider install.

Providers are selected based on:
- Actual availability
- Authorization
- Supported capabilities
- User preference
- Operation requirements

CRITICAL security findings block installation across all providers. No fallback
can bypass signature mismatch, corrupted packages, security rejection, Android
policy restrictions, or user cancellation.

## Security Engine

Hybrid malware detection:
1. MalwareBazaar hash lookup
2. Local YARA scanning (native libyara via JNI)
3. Optional YARAify cloud scanning (disabled by default, requires consent)

Threat aggregation preserves individual source findings. CRITICAL blocks,
HIGH requires confirmation. No majority voting for safety.

## Database

Room/SQLite with migrations. Core entities:
- installed_apps
- installation_history
- malware_scans
- malware_detections
- yara_rule_sets
- threat_intelligence_cache

Foreign key integrity, transaction safety, appropriate indexing, cache
expiration, provenance preservation.

## Launcher Visibility

Activity-alias strategy: LauncherActivityAlias carries MAIN/LAUNCHER filters.
Enabling/disabling the alias shows/hides the app from launcher/drawer while
keeping package registration, intent handling, and Settings → Apps intact.
