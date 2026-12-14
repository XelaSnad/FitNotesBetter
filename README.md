# FitNotesBetter

A native Android successor to FitNotes, built in Kotlin. This repository is at the P0 "parity"
stage. The first module is `core`, a plain Kotlin library with no Android dependency. It reads
FitNotes backups and handles workout CSV import and export. The Android app (`:app`, Jetpack Compose)
comes in a later PR.

## Modules

- `core`: domain model, `.fitnotes` backup reader, workout CSV codec. JVM only, so it runs in unit tests without an emulator.

## Backup format (verified against a real FitNotes 25.1 backup, schema user_version 22)

- The `.fitnotes` file is a **plain SQLite 3 database**. The reader also accepts a gzip-wrapped copy, but FitNotes does not produce one in the file we tested. The teardown in `fitnotes-spec` guessed gzip; that guess is wrong for this backup.
- Schema columns added in later versions are optional. A missing column takes its FitNotes default.
- Dates are ISO `yyyy-MM-dd` text.
- `training_log.metric_weight` is a bare integer in the global unit (`settings.metric = 1` means kg). No ×1000 scaling was seen.

Imported: categories, exercises (with notes and favourite flag), logged sets (`training_log`), workout comments, body weight.

Not imported yet (reported as `skippedTables` with row counts): routines, workout groups, goals, barbells, plates, measurements, graph favourites, rep-max favourites, workout times.

## Workout CSV

Header: `date,category,exercise,weight,unit,reps`, one row per set. Fields follow RFC 4180. Exercises and categories are written by name, so the file can be re-imported. Rows with problems are skipped and reported with their line number.

## Build and test

Requires JDK 21 and Gradle 8.x. A Gradle wrapper is not committed yet.

    gradle :core:test

Test fixtures are synthetic, built in code. No real backup or export is committed. `*.fitnotes` and `*.sqlite` are in `.gitignore`.

## Open items

- Confirm the weight unit mapping for `training_log.unit` (currently 0 follows the global setting; 2 and 3 are read as kg and lb).
- Confirm the exact CSV header of the official FitNotes export, if import from that format is needed.
- Port the reader to the Android app via `android.database.sqlite` (the `TableSource` interface is the seam).

## Android app (`:app`)

Compose UI, minimum SDK 26. The screen imports a backup and shows counts and skipped tables.
`AndroidSqliteSource` reads the file through `android.database.sqlite`.

Status: source only. This container has no Android SDK, and `dl.google.com` is blocked here, so the
app has **not been compiled or run**. The first verification step is `gradle -PincludeApp :app:assembleDebug`
on a machine with the SDK, then a screenshot on an emulator.

Known issue: `core` still depends on `sqlite-jdbc` for `SqliteFileSource`, which is JVM-only. Before
release, move that class into a JVM-only module so the APK doesn't ship the JDBC driver.
