package io.github.trysac.gradle_convention_plugins

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

/** Runs real Gradle builds that apply the built jar by plugin id; CI only. */
@Tag("conformance")
class GradleIntegrationConformanceTest {
    @Test
    fun conventionReportRunsInARealBuild(
        @TempDir dir: Path,
    ) {
        val (code, output) = report(dir, listOf("kotlin-library", "quality"))
        assertEquals(0, code, output)
        assertTrue(output.contains("javaVersion [applied] expected=21 actual=21"), output)
    }

    @Test
    fun theExtensionIsConfiguredInTheBuildScript(
        @TempDir dir: Path,
    ) {
        val (code, output) =
            report(dir, listOf("kotlin-library"), "conventions { javaVersion = 21; warningsAsErrors = true }")
        assertEquals(0, code, output)
        assertTrue(output.contains("javaVersion [applied] expected=21 actual=21"), output)
    }

    @Test
    fun aDynamicVersionStopsTheBuild(
        @TempDir dir: Path,
    ) {
        // Declared after the plugin is applied, so only the check at the end of the evaluation can see it.
        val script = "configurations { custom }\ndependencies { custom 'org.example:lib:1.+' }"
        val (code, output) = report(dir, listOf("quality"), script)
        assertNotEquals(0, code, output)
        assertTrue(output.contains("org.example:lib:1.+ in configuration 'custom'"), output)
    }

    @Test
    fun aMissingAndroidPluginStopsTheBuild(
        @TempDir dir: Path,
    ) {
        val (code, output) = report(dir, listOf("android-library"))
        assertNotEquals(0, code, output)
        assertTrue(output.contains("requires the plugin 'com.android.library'"), output)
    }

    /** Runs `java scripts/Gradle.java --offline conventionReport` on a project made of [plugins] and [script]. */
    private fun report(
        dir: Path,
        plugins: List<String>,
        script: String = "",
    ): Pair<Int, String> {
        val root = Path.of("").toAbsolutePath()
        val apply = plugins.joinToString("\n") { "apply plugin: 'io.github.trysac.$it'" }
        Files.writeString(dir.resolve("settings.gradle"), "rootProject.name = 'demo'\n")
        Files.writeString(
            dir.resolve("build.gradle"),
            "buildscript { dependencies { classpath(files('${builtJar(root)}')) } }\n$apply\n$script\n",
        )
        val process =
            ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                root.resolve("scripts/Gradle.java").toString(),
                "--offline",
                "-p",
                dir.toString(),
                "conventionReport",
            ).directory(root.toFile())
                .redirectErrorStream(true)
                .start()
        val output = process.inputStream.bufferedReader().readText()
        return process.waitFor() to output
    }

    private fun builtJar(root: Path): String {
        val buildRoot =
            System.getenv("FABRICA_BUILD_DIR")?.takeIf { it.isNotEmpty() }?.let { Path.of(it).resolve("build") }
                ?: root.resolve("build")
        val jars =
            buildRoot
                .resolve("libs")
                .toFile()
                .listFiles { f -> f.name.endsWith(".jar") }
                .orEmpty()
        assertTrue(jars.isNotEmpty(), "built jar missing")
        return jars.first().absolutePath.replace(File.separatorChar, '/')
    }
}
