# Contributing to InstallerYZ

Thank you for considering contributing to InstallerYZ! This document outlines the contribution process.

## Code of Conduct

Please read and follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Getting Started

1. Fork the repository and clone your fork.
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Make your changes following the coding standards below.
4. Build and test: `./gradlew build` and `./gradlew test`
5. Commit your changes with a descriptive message.
6. Push to your fork and open a Pull Request.

## Coding Standards

- Use Kotlin with Jetpack Compose for UI.
- Follow Clean Architecture: UI must not call installation providers directly.
- Domain must not depend on database implementations.
- Provider implementations must not depend on each other.
- Package modules must not depend on feature modules.
- No TODO placeholders for required functionality.
- No fake implementations or simulated results.
- No main-thread I/O.
- No secrets in source code.
- Write production-oriented code.

## Testing

All contributions must include tests:
- Unit tests for domain logic.
- Integration tests for feature modules.
- Database tests with Room migrations.
- Provider tests for each installation provider.
- Security tests for YARA, MalwareBazaar, and threat aggregation.
- UI tests for all screens.
- Accessibility tests.

## Pull Request Process

1. Ensure all tests pass: `./gradlew test connectedAndroidTest`
2. Update documentation if your change affects behavior.
3. Add an entry to CHANGELOG.md.
4. Request review from maintainers.

## Security

Do not disclose security vulnerabilities publicly. See [SECURITY.md](SECURITY.md) for responsible disclosure instructions.
