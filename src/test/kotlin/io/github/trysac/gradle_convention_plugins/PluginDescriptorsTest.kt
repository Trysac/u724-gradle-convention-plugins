package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Plugin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

/** Tests of the plugin descriptors. */
class PluginDescriptorsTest {
    /** The Gradle type is `org.gradle.api.Plugin<Project>`. */
    @Test
    fun pluginsImplementPluginOfProject() {
        assertTrue(Plugin::class.java.isAssignableFrom(KotlinLibraryConvention::class.java))
        assertTrue(Plugin::class.java.isAssignableFrom(AndroidLibraryConvention::class.java))
        assertTrue(Plugin::class.java.isAssignableFrom(QualityConvention::class.java))
    }

    @Test
    fun everyDescriptorCreatesItsPlugin(
        @TempDir dir: Path,
    ) {
        assertEquals(3, PluginDescriptors.ids.size)
        for (id in PluginDescriptors.ids.keys) {
            val file = javaClass.classLoader.getResource(PluginDescriptors.descriptorPath(id))
            assertNotNull(file, "$id has no descriptor in the library")
            assertEquals(PluginDescriptors.descriptorText(id), file!!.readText())
            val project = newProject(dir)
            project.pluginManager.apply(id)
            assertTrue(project.pluginManager.hasPlugin(id))
            assertTrue(project.extensions.findByName(ConventionsExtension.NAME) != null)
        }
    }

    @Test
    fun descriptorsAreKeptWithTheSources() {
        for (id in PluginDescriptors.ids.keys) {
            val file = Path.of("src/main/resources").resolve(PluginDescriptors.descriptorPath(id))
            assertEquals(PluginDescriptors.descriptorText(id), Files.readString(file))
        }
    }

    @Test
    fun writesDescriptorFiles(
        @TempDir dir: Path,
    ) {
        val written = PluginDescriptors.writeAll(dir)
        assertEquals(3, written.size)
        val kotlin = dir.resolve("META-INF/gradle-plugins/io.github.trysac.kotlin-library.properties")
        assertEquals(PluginDescriptors.descriptorText("io.github.trysac.kotlin-library"), Files.readString(kotlin))
        assertEquals(
            "META-INF/gradle-plugins/io.github.trysac.quality.properties",
            PluginDescriptors.descriptorPath("io.github.trysac.quality"),
        )
    }

    @Test
    fun unknownIdIsRejected() {
        assertEquals(
            "unknown_plugin_id",
            assertThrows<ConventionException> { PluginDescriptors.descriptorText("nope") }.code,
        )
    }
}
