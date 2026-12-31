package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Action
import org.gradle.api.Project

/** Adapter to the `android` extension, reached by name. */
internal object AndroidSupport {
    /** One value of the android extension that follows a convention until the module sets its own. */
    private class Managed(
        val key: String,
        val target: Any,
        val wanted: () -> Any?,
    ) {
        private var written: Any? = null

        fun current(): Any? = ExtensionAdapter.getOrNull(target, key)

        /** Writes the wanted value, unless the module changed the one written before. */
        fun sync() {
            val value = wanted() ?: return
            val now = current()
            if (now != value && now == written) {
                ExtensionAdapter.set(target, key, value)
            }
            if (current() == value) {
                written = value
            }
        }
    }

    fun configure(
        project: Project,
        ext: ConventionsExtension,
    ) {
        val android =
            project.extensions.findByName("android")
                ?: throw ConventionException("extension_missing", "extension 'android' was not found on the project")
        val defaultConfig = ExtensionAdapter.get(android, "defaultConfig")
        val values =
            listOf(
                Managed("compileSdk", android) { ext.compileSdk.get() },
                Managed("minSdk", defaultConfig) { ext.minSdk.get() },
                Managed("namespace", android) { ext.namespace.orNull },
            )
        values.forEach { it.sync() }
        // `conventions { }` runs after the plugins are applied: read it again just before Android reads its DSL.
        project.extensions.findByName("androidComponents")?.let { components ->
            ExtensionAdapter.call(components, "finalizeDsl", Action<Any> { values.forEach { it.sync() } })
        }
        ext.contribute("android-library.sdk") {
            val expected =
                mapOf(
                    "compileSdk" to ConventionsExtension.DEFAULT_COMPILE_SDK.toString(),
                    "minSdk" to ConventionsExtension.DEFAULT_MIN_SDK.toString(),
                    "namespace" to ext.namespace.orNull,
                )
            values.mapNotNull { value ->
                expected[value.key]?.let { ConventionCheck.compare(value.key, it, value.current().toString()) }
            }
        }
    }
}
