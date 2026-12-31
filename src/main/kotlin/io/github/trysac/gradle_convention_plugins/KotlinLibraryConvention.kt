package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion

/** Applies the Java toolchain, UTF-8, JUnit Platform and reproducible archive rules to a Kotlin library. */
public class KotlinLibraryConvention : Plugin<Project> {
    override fun apply(project: Project) {
        val ext = ConventionsExtension.ensure(project)
        project.pluginManager.apply("java-library")
        val javaExt = project.extensions.getByType(JavaPluginExtension::class.java)
        javaExt.toolchain.languageVersion.convention(ext.javaVersion.map { JavaLanguageVersion.of(it) })
        project.tasks.withType(JavaCompile::class.java).configureEach { it.options.encoding = "UTF-8" }
        project.tasks.withType(Test::class.java).configureEach { it.useJUnitPlatform() }
        project.tasks.withType(AbstractArchiveTask::class.java).configureEach {
            it.isPreserveFileTimestamps = false
            it.isReproducibleFileOrder = true
        }
        ext.contribute("kotlin-library.java") {
            listOf(
                ConventionCheck.compare(
                    "javaVersion",
                    ConventionsExtension.DEFAULT_JAVA_VERSION.toString(),
                    javaExt.toolchain.languageVersion
                        .get()
                        .asInt()
                        .toString(),
                ),
            )
        }
        project.pluginManager.withPlugin(KOTLIN_PLUGIN_ID) { KotlinSupport.configure(project, ext) }
    }

    /** Plugin id this convention reacts to. */
    public companion object {
        /** Id of the Kotlin JVM plugin. */
        public const val KOTLIN_PLUGIN_ID: String = "org.jetbrains.kotlin.jvm"
    }
}
