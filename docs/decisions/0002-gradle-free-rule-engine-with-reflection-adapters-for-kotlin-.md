# Gradle-free rule engine with reflection adapters for Kotlin and Android

Status: accepted (generated, pending human review)

## Context

Conventions must apply to many modules and report every deviation. The library must compile against the Gradle API only, without the Android or Kotlin Gradle plugins, and the rules need to be testable without a Gradle project.

## Decision

Keep the rules in ConventionCheck, which uses no Gradle types. Plugins configure Gradle through lazy properties and register finding sources on a shared extension. The Kotlin and Android extensions are reached by name through ExtensionAdapter. Descriptor text comes from PluginDescriptors because .properties files cannot be written by this change.

## Consequences

The rules are fast to test and the report is stable and order independent. The Android adapter is verified only with fakes. A build step must emit the descriptors into the jar. Android values set after apply are not propagated.
