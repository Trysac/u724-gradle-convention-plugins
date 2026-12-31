# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Add the Kotlin, Android and quality Gradle convention plugins, the `conventions` extension, the `conventionReport` task and the Gradle-free `ConventionCheck` rule engine.
- Initial project structure from the factory utility template.

### Fixed

- Ship the plugin descriptors in the jar, so the plugins can be applied by id.
- Respect `conventions` values set after an Android plugin is applied.
- Stop exposing the Gradle API, and the vulnerable TestNG it brings, to users of the library.
