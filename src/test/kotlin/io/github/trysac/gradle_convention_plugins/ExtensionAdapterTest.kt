package io.github.trysac.gradle_convention_plugins

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** A fake child object. */
class Child {
    var value: String? = "x"
}

/** A fake extension. */
class Holder {
    var size: Int? = null
    val child = Child()
    val empty: Any? = null
}

/** Tests of the reflection adapter. */
class ExtensionAdapterTest {
    @Test
    fun readsAndWrites() {
        val holder = Holder()
        ExtensionAdapter.set(holder, "size", 3)
        assertEquals(3, holder.size)
        assertEquals(3, ExtensionAdapter.get(holder, "size"))
        assertEquals("x", ExtensionAdapter.get(ExtensionAdapter.get(holder, "child"), "value"))
    }

    @Test
    fun reportsMissingMembers() {
        val holder = Holder()
        assertEquals("member_missing", assertThrows<ConventionException> { ExtensionAdapter.get(holder, "nope") }.code)
        assertEquals("member_null", assertThrows<ConventionException> { ExtensionAdapter.get(holder, "empty") }.code)
        assertEquals(
            "setter_missing",
            assertThrows<ConventionException> { ExtensionAdapter.set(holder, "size", "text") }.code,
        )
        assertEquals(
            "setter_missing",
            assertThrows<ConventionException> { ExtensionAdapter.set(holder, "nope", 1) }.code,
        )
    }
}
