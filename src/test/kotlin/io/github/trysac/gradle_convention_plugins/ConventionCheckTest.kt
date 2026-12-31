package io.github.trysac.gradle_convention_plugins

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Unit tests of the rule engine. */
class ConventionCheckTest {
    @Test
    fun compareAppliedAndOverridden() {
        assertEquals(FindingStatus.APPLIED, ConventionCheck.compare("javaVersion", "21", "21").status)
        val f = ConventionCheck.compare("javaVersion", "21", "17")
        assertEquals(FindingStatus.OVERRIDDEN, f.status)
        assertEquals("javaVersion [overridden] expected=21 actual=17", f.render())
    }

    @Test
    fun compareRejectsBadInput() {
        assertEquals("blank_input", assertThrows<ConventionException> { ConventionCheck.compare(" ", "a", "b") }.code)
        val long = "x".repeat(201)
        assertEquals(
            "input_too_long",
            assertThrows<ConventionException> { ConventionCheck.compare(long, "a", "b") }.code,
        )
        assertThrows<ConventionException> { ConventionCheck.compare("k", long, "b") }
        assertThrows<ConventionException> { ConventionCheck.compare("k", "a", long) }
    }

    @Test
    fun detectsDynamicVersions() {
        for (v in listOf(
            "1.+",
            "latest.release",
            "latest.integration",
            "latest",
            "[1.0,2.0)",
            "(1.0,)",
            "]1.0,2.0]",
            " 2.+ ",
        )) {
            assertTrue(ConventionCheck.isDynamicVersion(v), v)
        }
        for (v in listOf("1.2.3", "", "1.0-SNAPSHOT", "latestfoo", "2.0.0-rc1", "1.0+build")) {
            assertFalse(ConventionCheck.isDynamicVersion(v), v)
        }
        assertThrows<ConventionException> { ConventionCheck.isDynamicVersion("1".repeat(201)) }
    }

    @Test
    fun findDynamicReportsCoordinatesAndConfiguration() {
        val deps =
            listOf(
                DeclaredDependency("implementation", "org.example", "lib", "1.+"),
                DeclaredDependency("api", "org.example", "other", "1.2.3"),
                DeclaredDependency("testImplementation", "org.example", "tool", "latest.release"),
            )
        val found = ConventionCheck.findDynamic(deps)
        assertEquals(2, found.size)
        assertTrue(found.all { it.status == FindingStatus.VIOLATION })
        assertEquals("org.example:lib:1.+", deps[0].coordinates)
        assertTrue(found.any { it.detail.contains("'testImplementation'") && it.actual == "latest.release" })
    }

    @Test
    fun limitsEntries() {
        val many = List(ConventionCheck.MAX_ENTRIES + 1) { DeclaredDependency("c", "g", "n$it", "1") }
        assertEquals("too_many_entries", assertThrows<ConventionException> { ConventionCheck.findDynamic(many) }.code)
        val findings =
            List(ConventionCheck.MAX_ENTRIES + 1) { ConventionFinding("k$it", FindingStatus.APPLIED, "a", "a") }
        assertThrows<ConventionException> { ConventionCheck.normalize(findings) }
    }

    @Test
    fun renderSortsAndDeduplicates() {
        val a = ConventionFinding("b", FindingStatus.APPLIED, "1", "1")
        val b = ConventionFinding("a", FindingStatus.OVERRIDDEN, "1", "2", "why")
        assertEquals(
            "a [overridden] expected=1 actual=2 (why)\nb [applied] expected=1 actual=1",
            ConventionCheck.render(listOf(a, b, a)),
        )
    }
}
