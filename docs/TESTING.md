# Testing

## Running

```sh
java scripts/Gradle.java test   # JUnit 5 and jqwik tests
java scripts/Check.java         # all gates
```

## Test files

All tests are in `src/test/kotlin/io/github/trysac/gradle_convention_plugins/`.

- `ConventionCheckTest.kt`: unit tests of the rule engine. Comparison as applied or overridden, rejection of blank and too long input, detection of dynamic versions, reporting of dynamic dependencies with coordinates and configuration, entry limits, and sorted, de-duplicated rendering.
- `ConventionCheckPropertiesTest.kt`: jqwik property tests. `reportIsStable` checks that the report does not depend on input order; `aFinalPlusIsAlwaysDynamic` and `plainVersionsAreFixed` check version detection.
- `ConventionPluginsTest.kt`: applies the plugins to `ProjectBuilder` projects and reads the tasks and extensions. Covers the Kotlin toolchain and archive rules, values set after apply, the Kotlin and Android adapters on fake extensions, the missing Android plugin, dynamic versions in `QualityConvention`, repeated and reordered application, and source limits.
- `ExtensionAdapterTest.kt`: reads and writes properties of fake objects and checks the adapter's error codes.
- `PluginDescriptorsTest.kt`: checks that each plugin id has a descriptor in `src/main/resources`, that the descriptor creates its plugin, and that `writeAll` writes the files.
- `ReadmeExampleTest.kt`: checks that the README contains the key commands and that the usage example produces the documented line.
- `GradleIntegrationConformanceTest.kt`: tagged `conformance`. Runs `java scripts/Gradle.java --offline` on a small project that applies the built jar. It needs a built jar and a Gradle download.
- `TestProjects.kt`: helper that creates `ProjectBuilder` projects.

## Policy

- Tests exercise the public API and assert returned values, thrown `ConventionException` codes and messages.
- Property tests state invariants such as order independence and idempotence.
- Unit tests use no network and no wall clock.
- The conformance test is excluded from local runs by its tag and runs in CI.
