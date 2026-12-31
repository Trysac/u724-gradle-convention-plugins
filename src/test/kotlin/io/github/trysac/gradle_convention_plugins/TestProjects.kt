package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import java.nio.file.Files
import java.nio.file.Path

/** Creates a fresh ProjectBuilder project below [root]. */
internal fun newProject(root: Path): Project {
    val dir = Files.createTempDirectory(root, "p")
    return try {
        build(dir)
    } catch (e: org.gradle.api.GradleException) {
        // The first ProjectBuilder call of a JVM can fail while injecting legacy types; the retry works.
        build(Files.createTempDirectory(root, "r"), e)
    }
}

private fun build(
    dir: Path,
    previous: Throwable? = null,
): Project {
    check(previous == null || previous.message != null) { "unexpected failure" }
    return ProjectBuilder
        .builder()
        .withProjectDir(dir.toFile())
        .withGradleUserHomeDir(Files.createDirectories(dir.resolve("home")).toFile())
        .build()
}
