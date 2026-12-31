# Security notes

## Threat model

`io.github.trysac:gradle-convention-plugins` is a library that runs inside the Gradle build of the consuming project. It performs no network access and no shell execution. The rule engine `ConventionCheck` performs no I/O.

Defended:

- **Supply chain**: the library depends only on the Gradle API; the Android and Kotlin plugins are not dependencies. Dependencies are pinned to exact versions in `build.gradle.kts`, the resolved configurations are locked in `gradle.lockfile`, and OSV-Scanner runs over the locked dependencies in the gates.
- **Leaked secrets**: `gitleaks` runs in the local gates and in CI; `.env` files are git-ignored.
- **Untrusted input**: `ConventionCheck` rejects blank keys with `blank_input`, rejects texts longer than 200 characters with `input_too_long`, and rejects more than 10,000 entries with `too_many_entries`. Finding sources are limited to 100 per project with `too_many_sources`.
- **Dynamic dependency versions**: `QualityConvention` fails the build on `1.+`, `latest`, `latest.release`, `latest.integration` and version ranges, so dependency resolution cannot pick a different artifact silently.

Not defended:

- The reflection adapter `ExtensionAdapter` calls getters and setters of the `kotlin` and `android` extensions by name and invokes any matching public method. It trusts the objects the Gradle build already provides; it does not protect against a malicious build script or plugin.
- `PluginDescriptors.writeAll` writes files below the directory it is given and does not restrict the path.
- Dependency versions are checked only for the forms listed above; the library does not check the integrity or signature of any artifact.
- The Android integration has been tested only with a fake extension.

## Publishing

The repository does not publish artifacts. A future release would be a git tag; publishing to Maven Central would need a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
