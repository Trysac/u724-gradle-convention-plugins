# Architecture

## Layers

- `ConventionCheck`, `ConventionFinding`, `DeclaredDependency`: the rule engine. It uses no Gradle type, so it is unit and property tested alone (`reportIsStable`).
- `ConventionsExtension`: the `conventions { }` extension with lazy `Property` values. Plugins register finding sources; `report()` evaluates them on demand, so a value set after `apply` is respected and reported.
- `KotlinLibraryConvention`, `AndroidLibraryConvention`, `QualityConvention`: the plugins. They are idempotent: the extension, the `conventionReport` task and each finding source are created once, so repeated or reordered application gives the same report.
- `ExtensionAdapter`, `KotlinSupport`, `AndroidSupport`: reach the `kotlin` and `android` extensions by getter and setter name, so the library does not depend on those plugins.
- `PluginDescriptors`: ids, classes and descriptor text.

## Decisions

- Overrides: the module wins. The toolchain uses `convention(...)`, and the report compares the default with the real value.
- Android values are written when `com.android.library` is applied; later changes to the extension properties are not pushed to Android, but module settings are reported.
- Limits: keys and versions at most 200 characters, at most 10,000 entries, at most 100 finding sources. Errors are `ConventionException` with a stable `code`.
