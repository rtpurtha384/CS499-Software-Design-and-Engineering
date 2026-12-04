# Architecture and design decisions

## Original design

The original Java Android application placed authentication and event-management logic close to the activity layer, with SQLite persistence handled by `DatabaseHelper`. Accounts shared the event list and credentials were stored in plaintext.

## Enhanced design

```mermaid
flowchart TD
    L[LoginActivity] --> A[AuthenticationService]
    H[HomeActivity / EditEventActivity] --> E[EventService]
    A --> U[UserRepository]
    E --> R[EventRepository]
    E -.-> V[EventValidator]
    E -.-> S[SessionManager]
    U --> D[DatabaseHelper]
    R --> D
    D -.-> P[PasswordHasher]
    D --> Q[(SQLite v4)]
```

| Component | Responsibility |
|---|---|
| Activities | User interaction and display |
| AuthenticationService | Credential input checks, registration and login orchestration |
| EventService | Event validation and authenticated user context |
| UserRepository / EventRepository | Encapsulate calls to DatabaseHelper |
| EventValidator | Required title/date/time and nonnegative reminder offset checks |
| SessionManager | Process-local authenticated user ID; not persisted |
| DatabaseHelper | SQLite schema, migrations, parameterized queries and persistence |
| PasswordHasher | Salted key derivation and verification |

## Credential handling

New accounts store a PBKDF2WithHmacSHA1 hash with a random 16-byte salt, 210,000 iterations and a 256-bit derived key. The stored format includes algorithm identifier, iteration count, salt and derived key. Verification validates the format and lengths, bounds the iteration count and uses MessageDigest.isEqual for comparison. Android Base64 supports the selected minimum SDK. The algorithm choice reflects compatibility, not a claim of current production-standard strength.

Version 3 adds `password_hash`. A successful legacy login verifies the old plaintext value, writes a hash and clears the plaintext column within a transaction. Accounts that have not logged in may still retain plaintext values; clearing a column is not a guarantee of forensic erasure.

## Event ownership and migration

Version 4 recreates the events table with a non-null user_id foreign key referencing users.id. Foreign-key enforcement is enabled in onConfigure. Reads, updates and deletions use the authenticated user ID in their selection predicates. The service obtains that ID from SessionManager. Legacy shared events are discarded because ownership cannot safely be inferred; accounts are preserved. This is an intentional educational-data migration trade-off, not a suitable general-purpose production migration.

## Trade-offs and limitations

The extra layers improve separation of concerns but add classes and indirection. Repositories and services still depend on Android Context and event reads expose Cursor objects; this is not a fully platform-independent architecture. EventValidator can be tested without Android. Date/time format validation is limited, the session is process-local, and the database is not independently encrypted by this enhancement. Backup is disabled in the manifest, but this is not a complete defense against device compromise. SMS settings and permission handling do not implement scheduled SMS delivery. Future production work could include a stronger credential policy, modern hashing configuration, non-destructive migration planning and more extensive security and UI testing.
