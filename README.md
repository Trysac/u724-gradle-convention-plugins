# gradle-convention-plugins

Gradle convention plugins that apply the same Kotlin and Android build rules to every module and report each deviation.

In a project with thirty modules every build file repeats the same options, and one of them always differs. These plugins hold the rules in one place, apply them to each module, and list every module value that differs from the convention.

## Install

The package is not published. Build it from the repository and put the jar on the build classpath:

```
git clone https://github.com/Trysac/u724-gradle-convention-plugins
cd u724-gradle-convention-plugins
java scripts/Gradle.java build
```

Then, in the `build.gradle.kts` of each module:

```kotlin
buildscript {
    dependencies { classpath(files("/path/to/u724-gradle-convention-plugins/build/libs/gradle-convention-plugins-0.1.0.jar")) }
}

apply(plugin = "io.github.trysac.kotlin-library")
apply(plugin = "io.github.trysac.quality")
```

The third plugin id is `io.github.trysac.android-library`; the module must also apply `com.android.library`.

The library compiles against the Gradle API 8.x. It does not depend on the Android or Kotlin Gradle plugins; it reaches their extensions by name through a small reflection adapter.

## Usage

```kotlin
import io.github.trysac.gradle_convention_plugins.ConventionCheck

fun main() {
    println(ConventionCheck.compare("javaVersion", "21", "17").render())
}
```

Prints `javaVersion [overridden] expected=21 actual=17`.

### Public API

- `KotlinLibraryConvention`: Java toolchain 21, UTF-8 for `JavaCompile`, `useJUnitPlatform()` for `Test`, reproducible archives without file timestamps, and `allWarningsAsErrors` for Kotlin when the Kotlin JVM plugin is applied.
- `AndroidLibraryConvention`: sets `compileSdk` (34), `minSdk` (24) and the namespace once `com.android.library` is applied. Without that plugin it throws `ConventionException` with code `android_plugin_missing`.
- `QualityConvention`: fails the build with code `dynamic_version` when a module declares a dynamic version such as `1.+`, `latest` or `latest.release`, or a range. The message lists coordinates and configuration, at most 10 entries.
- `ConventionsExtension`: the `conventions { }` block with lazy properties `javaVersion`, `warningsAsErrors`, `compileSdk`, `minSdk` and `namespace`. A value set after `apply` is respected. The task `conventionReport` prints each value as `applied`, `overridden` or `violation`.
- `ConventionCheck`: the rule engine with no Gradle types. `compare`, `isDynamicVersion`, `findDynamic`, `normalize` and `render`.
- `ConventionFinding`, `FindingStatus`, `DeclaredDependency`: the data they return.
- `ConventionException`: the error type, with a stable `code` property.

Limits: keys, versions and texts are at most 200 characters; a blank key is rejected with code `blank_input`. At most 10,000 dependencies or findings, and at most 100 finding sources per project. Applying a plugin twice, or the three plugins in any order, gives the same report.

## Limits

- The Android part was tested only with a fake extension and never with the real Android plugin.
- Android values are written when `com.android.library` is applied and again just before Android reads its settings, so a `conventions { }` block after `apply` counts. A value that the module itself set in `android { }` is kept and reported.
- Publishing to the plugin portal, signing and iOS targets are not provided. This repository does not publish anything.

Security notes are in [docs/SECURITY.md](docs/SECURITY.md).

## How to verify

```
java scripts/Check.java
java scripts/Gradle.java test
```

The test `GradleIntegrationConformanceTest` (tag `conformance`) runs `java scripts/Gradle.java --offline` on a small project that uses the built jar. It is intended for CI.
