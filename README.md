# Event Tracking Application

**CS 499 — Enhancement One: Software Design and Engineering**  
Richard Purtha | Southern New Hampshire University

An Android application originally developed in June 2026 for CS 360 Mobile Architecture and Programming. The capstone enhancement improves maintainability, credential protection, user-specific data access, and testability while retaining the original event-management workflow.

## Features and improvements

- Account registration and login; chronological event listing, creation, editing and deletion; local SQLite persistence.
- SMS permission handling and reminder preferences (actual scheduled SMS delivery is not implemented in the supplied source).
- Service and repository layers separate application rules from activities and database operations.
- Salted PBKDF2 password hashing and login-triggered legacy credential migration.
- User-scoped event operations, foreign-key enforcement, process-local session state and centralized event validation.
- Android application backup disabled in the enhanced manifest.

## Artifact versions

| Version | Source | Download |
|---|---|---|
| Original baseline (`e993a15`) | [baseline-v1.0](https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering/tree/baseline-v1.0) | [ZIP](https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering/archive/refs/tags/baseline-v1.0.zip) |
| Instructor-reviewed enhancement (`8e3515d`) | [enhancement-v1.0](https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering/tree/enhancement-v1.0) | [ZIP](https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering/archive/refs/tags/enhancement-v1.0.zip) |

[Compare the implementations](https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering/compare/baseline-v1.0...enhancement-v1.0). The baseline preserves known educational security weaknesses; use synthetic data only. The tags preserve the reviewed code independently of later documentation commits.

## Build and run

The exported configuration uses Android Gradle Plugin 9.5.1, Gradle 9.6.0, a Java 21 Gradle daemon toolchain, Java 11 source/target compatibility, compile SDK 36.1, target SDK 36 and minimum SDK 24. Use Android Studio compatible with these versions and install the corresponding SDK platform and tools. Internet access may be needed for Gradle dependencies and toolchain provisioning.

1. Clone the repository and select the enhancement branch:
   ```powershell
   git clone --branch cs499-enhancement https://github.com/rtpurtha384/CS499-Software-Design-and-Engineering.git
   cd CS499-Software-Design-and-Engineering
   ```
2. Open the project root in Android Studio, configure the local SDK and Gradle JVM, and synchronize Gradle.
3. Start a dedicated emulator (API 24 or higher; preferably API 36 for the configured target). Select the app run configuration and launch the application.
4. Register synthetic accounts and exercise the event-management workflow.

No external database server is required. Do not upgrade a database containing valuable shared legacy events: the version 4 migration drops the old shared events table.

## Verification

The instructor-reviewed narrative reports **33 passing enhancement-specific automated tests**: 11 local validation tests, 8 password hashing tests, 8 database integration tests and 6 migration tests. The source contains all 33 test methods. Historical raw logs are unavailable; this documentation does not represent a fresh test execution.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.purtha_r_cs360_eventtrackingapp.EventValidatorTest"
```

With a dedicated Android emulator running and no other test device connected:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.example.purtha_r_cs360_eventtrackingapp.PasswordHasherTest,com.example.purtha_r_cs360_eventtrackingapp.DatabaseIntegrationTest,com.example.purtha_r_cs360_eventtrackingapp.DatabaseMigrationTest"
```

Use a disposable emulator because instrumentation runs previously affected development application data. See [testing and verification](docs/testing-and-verification.md) for coverage and limitations.

## Engineering documentation

- [Architecture and design decisions](docs/architecture.md)
- [Testing and verification](docs/testing-and-verification.md)
- [Enhancement summary and course outcomes](docs/enhancement-summary.md)

## Professional portfolio

[Richard Purtha — Computer Science ePortfolio](https://rtpurtha384.github.io/)

This project demonstrates skills relevant to software quality engineering and DevOps: incremental refactoring, reproducible build configuration, version control, secure data handling and automated verification. It is an educational local application, not a production-certified security solution.
