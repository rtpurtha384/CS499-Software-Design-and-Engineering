# Testing and verification

## Evidence and scope

The instructor-reviewed Enhancement One narrative reports 33 passing enhancement-specific tests and successful manual regression testing. The supplied source was inspected and contains the following test methods. Historical test logs/screenshots are unavailable; no fresh Android build or test run was performed during documentation preparation.

| Class | Environment | Test methods | Coverage |
|---|---|---:|---|
| EventValidatorTest | Local JUnit | 11 | Required fields, whitespace title, null/empty values, reminder offsets |
| PasswordHasherTest | Android instrumentation | 8 | Correct/incorrect passwords, salt variation, malformed hashes, null/empty inputs |
| DatabaseIntegrationTest | Android instrumentation | 8 | Registration, event ownership, retrieval, update and deletion restrictions |
| DatabaseMigrationTest | Android instrumentation | 6 | Schema upgrades, hash preservation, legacy login migration, foreign keys |
| **Total** | | **33** | |

The original template ExampleUnitTest and ExampleInstrumentedTest are excluded from this count.

## Reproduce targeted verification

From the enhanced project root on Windows, with Android Studio SDK and Gradle configuration available:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.purtha_r_cs360_eventtrackingapp.EventValidatorTest"
```

With a dedicated Android emulator running and no other test device connected:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.example.purtha_r_cs360_eventtrackingapp.PasswordHasherTest,com.example.purtha_r_cs360_eventtrackingapp.DatabaseIntegrationTest,com.example.purtha_r_cs360_eventtrackingapp.DatabaseMigrationTest"
```

The instrumentation command selects the three enhancement-specific classes. A full suite may include the template tests. Gradle commonly writes local reports under `app/build/reports/tests/` and connected test reports under `app/build/reports/androidTests/`; exact subdirectories depend on the build configuration.

## Manual regression checklist

Use synthetic accounts on a disposable emulator. The following scenarios were reported as passing in the narrative; the checklist is provided for future reproduction, not as a new execution record.

- Register and authenticate a test account.
- Create, view, edit and delete events.
- Verify event persistence after reopening the application and authenticating again.
- Register a second account and confirm that the first account's events are not visible.
- Confirm that switching back restores the first account's own event list.

## Lessons and limitations

Local validation tests avoid Android dependencies. Password hashing uses Android Base64, and database integration/migration tests exercise Android SQLite behavior. A migration assertion initially expected the wrong hash prefix; correcting the assertion and rerunning tests reinforced the importance of verifying test code. Instrumentation previously affected development application data; a dedicated emulator was used as a mitigation, and the underlying reset cause was not conclusively established. Never run destructive migration tests against valuable data.

Passing targeted tests does not establish full code coverage, absence of vulnerabilities, or compatibility across every Android version. No coverage percentage or independent performance benchmark is claimed.
