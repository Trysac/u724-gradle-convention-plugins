package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider

/** Adapter to the `kotlin` extension, reached by name. */
internal object KotlinSupport {
    fun configure(
        project: Project,
        ext: ConventionsExtension,
    ) {
        val kotlin =
            project.extensions.findByName("kotlin")
                ?: throw ConventionException("extension_missing", "extension 'kotlin' was not found on the project")
        val property = ExtensionAdapter.get(ExtensionAdapter.get(kotlin, "compilerOptions"), "allWarningsAsErrors")
        Property::class.java
            .getMethod("convention", Provider::class.java)
            .invoke(property, ext.warningsAsErrors)
        ext.contribute("kotlin-library.warnings") {
            listOf(
                ConventionCheck.compare("warningsAsErrors", "true", (property as Property<*>).get().toString()),
            )
        }
    }
}
