package io.github.trysac.gradle_convention_plugins

import net.jqwik.api.Arbitraries
import net.jqwik.api.Arbitrary
import net.jqwik.api.ForAll
import net.jqwik.api.Property
import net.jqwik.api.Provide
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.random.Random

/** Property tests of the rule engine. */
class ConventionCheckPropertiesTest {
    @Provide
    fun keyLists(): Arbitrary<List<String>> =
        Arbitraries
            .strings()
            .alpha()
            .ofMinLength(1)
            .ofMaxLength(6)
            .list()
            .ofMaxSize(20)

    @Provide
    fun texts(): Arbitrary<String> = Arbitraries.strings().ofMaxLength(20)

    @Property
    fun reportIsStable(
        @ForAll("keyLists") keys: List<String>,
        @ForAll seed: Long,
    ) {
        val findings = keys.map { ConventionCheck.compare(it, it, if (it.length % 2 == 0) it else "x") }
        val shuffled = findings.shuffled(Random(seed))
        assertEquals(ConventionCheck.render(findings), ConventionCheck.render(shuffled))
    }

    @Property
    fun aFinalPlusIsAlwaysDynamic(
        @ForAll("texts") a: String,
    ) {
        assertTrue(ConventionCheck.isDynamicVersion("$a+"))
    }

    @Property
    fun plainVersionsAreFixed(
        @ForAll("smallInts") a: Int,
        @ForAll("smallInts") b: Int,
    ) {
        assertFalse(ConventionCheck.isDynamicVersion("$a.$b"))
    }

    @Provide
    fun smallInts(): Arbitrary<Int> = Arbitraries.integers().between(0, 99)
}
