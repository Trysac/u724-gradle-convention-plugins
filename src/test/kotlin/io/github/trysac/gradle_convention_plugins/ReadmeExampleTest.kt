package io.github.trysac.gradle_convention_plugins

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

/** Executes the README example as written. */
class ReadmeExampleTest {
    @Test
    fun readmeMentionsKeyLiterals() {
        val text = Files.readString(Path.of("README.md"))
        for (literal in listOf(
            "java scripts/Gradle.java",
            "com.android.library",
            "KotlinLibraryConvention",
            "conformance",
        )) {
            assertTrue(text.contains(literal), literal)
        }
    }

    @Test
    fun readmeExample() {
        val line = ConventionCheck.compare("javaVersion", "21", "17").render()
        assertEquals("javaVersion [overridden] expected=21 actual=17", line)
    }
}
