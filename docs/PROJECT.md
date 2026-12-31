# Project record

## Objective

Provide Gradle convention plugins that apply the same Kotlin and Android build rules to every module and report each deviation from those rules.

## Scope

- In scope: the public API documented in [README.md](../README.md): `KotlinLibraryConvention`, `AndroidLibraryConvention`, `QualityConvention`, `ConventionsExtension`, `ConventionCheck`, `ConventionFinding`, the `conventionReport` task, and the plugin ids `io.github.trysac.kotlin-library`, `io.github.trysac.android-library` and `io.github.trysac.quality`.
- The library compiles against the Gradle API 8.x and does not depend on the Android or Kotlin Gradle plugins.

## Out of scope

- Publishing to the Gradle plugin portal or to Maven Central, signing, and release uploads.
- iOS and other non-JVM targets.
- Any dependency or I/O beyond the Gradle API that is not accepted through a decision record.

## Timeline

| Date | Event                                                 |
| ---- | ----------------------------------------------------- |
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric                  | Value               |
| ----------------------- | ------------------- |
| Tokens (input / output) | 797311 / 60419      |
| Hours (human)           | pending measurement |
| Cost (USD)              | 0.7455              |
