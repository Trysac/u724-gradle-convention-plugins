package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Property
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.junitplatform.JUnitPlatformOptions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import org.junit.jupiter.api.Test as JTest

/** A fake Kotlin compiler options object. */
class FakeKotlinOptions(
    val allWarningsAsErrors: Property<Boolean>,
)

/** A fake Kotlin extension. */
class FakeKotlin(
    val compilerOptions: FakeKotlinOptions,
)

/** A fake Android default config. */
class FakeDefaultConfig {
    var minSdk: Int? = null
}

/** A fake Android extension. */
class FakeAndroid {
    var compileSdk: Int? = null
    var namespace: String? = null
    val defaultConfig = FakeDefaultConfig()
}

/** A fake of `androidComponents`, which runs its callbacks once the build file was read. */
class FakeAndroidComponents {
    private val callbacks = mutableListOf<Action<in FakeAndroid>>()

    /** Registers [callback], like the real extension. */
    fun finalizeDsl(callback: Action<in FakeAndroid>) {
        callbacks.add(callback)
    }

    /** Runs the callbacks on [android]. */
    fun finish(android: FakeAndroid) = callbacks.forEach { it.execute(android) }
}

/** Tests of the plugins on ProjectBuilder projects. */
class ConventionPluginsTest {
    private fun ext(p: Project) = p.extensions.getByType(ConventionsExtension::class.java)

    @JTest
    fun kotlinLibraryAppliesRules(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(KotlinLibraryConvention::class.java)
        val javaExt = p.extensions.getByType(JavaPluginExtension::class.java)
        assertEquals(
            21,
            javaExt.toolchain.languageVersion
                .get()
                .asInt(),
        )
        val compile = p.tasks.register("compileExtra", JavaCompile::class.java).get()
        assertEquals("UTF-8", compile.options.encoding)
        assertTrue((p.tasks.getByName("test") as Test).options is JUnitPlatformOptions)
        val jar = p.tasks.getByName("jar") as Jar
        assertFalse(jar.isPreserveFileTimestamps)
        assertTrue(jar.isReproducibleFileOrder)
        assertNotNull(p.tasks.findByName(ConventionsExtension.REPORT_TASK))
    }

    @JTest
    fun valueSetAfterApplyIsRespectedAndReported(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(KotlinLibraryConvention::class.java)
        assertEquals(FindingStatus.APPLIED, ext(p).report().single().status)
        ext(p).javaVersion.set(17)
        assertEquals(
            17,
            p.extensions
                .getByType(JavaPluginExtension::class.java)
                .toolchain.languageVersion
                .get()
                .asInt(),
        )
        val f = ext(p).report().single { it.key == "javaVersion" }
        assertEquals(FindingStatus.OVERRIDDEN, f.status)
        assertEquals("21", f.expected)
        assertEquals("17", f.actual)
        assertTrue(ext(p).renderReport().contains("javaVersion [overridden] expected=21 actual=17"))
    }

    @JTest
    fun moduleToolchainWins(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(KotlinLibraryConvention::class.java)
        p.extensions.getByType(JavaPluginExtension::class.java).toolchain.languageVersion.set(
            org.gradle.jvm.toolchain.JavaLanguageVersion
                .of(11),
        )
        assertEquals("11", ext(p).report().single { it.key == "javaVersion" }.actual)
    }

    @JTest
    fun kotlinAdapterUsesLazyConvention(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        val prop = p.objects.property(Boolean::class.javaObjectType)
        p.extensions.add("kotlin", FakeKotlin(FakeKotlinOptions(prop)))
        p.pluginManager.apply(KotlinLibraryConvention::class.java)
        KotlinSupport.configure(p, ext(p))
        assertTrue(prop.get())
        ext(p).warningsAsErrors.set(false)
        assertFalse(prop.get())
        val f = ext(p).report().single { it.key == "warningsAsErrors" }
        assertEquals(FindingStatus.OVERRIDDEN, f.status)
        assertEquals("true", f.expected)
        assertEquals("false", f.actual)
    }

    @JTest
    fun kotlinAdapterNeedsExtension(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(KotlinLibraryConvention::class.java)
        assertEquals("extension_missing", assertThrows<ConventionException> { KotlinSupport.configure(p, ext(p)) }.code)
    }

    @JTest
    fun androidAdapterConfiguresFakeExtension(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        val fake = FakeAndroid()
        p.extensions.add("android", fake)
        p.pluginManager.apply(AndroidLibraryConvention::class.java)
        ext(p).namespace.set("com.example.lib")
        AndroidSupport.configure(p, ext(p))
        AndroidSupport.configure(p, ext(p))
        assertEquals(34, fake.compileSdk)
        assertEquals(24, fake.defaultConfig.minSdk)
        assertEquals("com.example.lib", fake.namespace)
        assertTrue(ext(p).report().all { it.status == FindingStatus.APPLIED })
        assertEquals(3, ext(p).report().size)
        fake.compileSdk = 35
        val f = ext(p).report().single { it.status == FindingStatus.OVERRIDDEN }
        assertEquals("compileSdk", f.key)
        assertEquals("34", f.expected)
        assertEquals("35", f.actual)
    }

    @JTest
    fun androidAdapterWithoutNamespaceAndExtension(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(AndroidLibraryConvention::class.java)
        assertEquals(
            "extension_missing",
            assertThrows<ConventionException> { AndroidSupport.configure(p, ext(p)) }.code,
        )
        p.extensions.add("android", FakeAndroid())
        AndroidSupport.configure(p, ext(p))
        assertEquals(2, ext(p).report().size)
    }

    @JTest
    fun androidValuesSetAfterApplyAreRespected(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        val fake = FakeAndroid()
        val components = FakeAndroidComponents()
        p.extensions.add("android", fake)
        p.extensions.add("androidComponents", components)
        p.pluginManager.apply(AndroidLibraryConvention::class.java)
        AndroidSupport.configure(p, ext(p))
        ext(p).compileSdk.set(35)
        ext(p).minSdk.set(26)
        ext(p).namespace.set("com.example.late")
        fake.defaultConfig.minSdk = 28
        components.finish(fake)
        assertEquals(35, fake.compileSdk)
        assertEquals(28, fake.defaultConfig.minSdk, "the module's own value wins")
        assertEquals("com.example.late", fake.namespace)
        val lines = ext(p).report().associate { it.key to "${it.expected}>${it.actual}" }
        assertEquals(
            mapOf("compileSdk" to "34>35", "minSdk" to "24>28", "namespace" to "com.example.late>com.example.late"),
            lines,
        )
    }

    @JTest
    fun androidWithoutPluginNamesIt(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        val error = assertThrows<ConventionException> { AndroidLibraryConvention.verify(p) }
        assertEquals("android_plugin_missing", error.code)
        assertTrue(error.message!!.contains("com.android.library"))
    }

    @JTest
    fun qualityRejectsDynamicVersions(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.pluginManager.apply(QualityConvention::class.java)
        p.configurations.create("custom")
        QualityConvention.verify(p)
        p.dependencies.add("custom", "org.example:fixed:1.2.3")
        QualityConvention.verify(p)
        p.dependencies.add("custom", "org.example:lib:1.+")
        p.dependencies.add("custom", "org.example:tool:latest.release")
        val error = assertThrows<ConventionException> { QualityConvention.verify(p) }
        assertEquals("dynamic_version", error.code)
        assertTrue(error.message!!.contains("org.example:lib:1.+ in configuration 'custom'"))
        assertTrue(error.message!!.contains("org.example:tool:latest.release"))
        assertEquals(2, ext(p).report().count { it.status == FindingStatus.VIOLATION })
    }

    @JTest
    fun qualityListsAtMostTenAndCountsRest(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.configurations.create("custom")
        for (i in 1..12) {
            p.dependencies.add("custom", "org.example:m$i:$i.+")
        }
        assertTrue(assertThrows<ConventionException> { QualityConvention.verify(p) }.message!!.endsWith("and 2 more"))
    }

    @JTest
    fun applyingTwiceGivesTheSameReport(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        p.configurations.create("custom")
        p.dependencies.add("custom", "org.example:lib:1.+")
        for (plugin in listOf<Plugin<Project>>(KotlinLibraryConvention(), QualityConvention())) {
            plugin.apply(p)
        }
        val once = ext(p).renderReport()
        for (plugin in listOf<Plugin<Project>>(KotlinLibraryConvention(), QualityConvention())) {
            plugin.apply(p)
        }
        assertEquals(once, ext(p).renderReport())
        assertEquals(1, p.tasks.names.count { it == ConventionsExtension.REPORT_TASK })
    }

    @JTest
    fun anyOrderOfAllThreeGivesTheSameReport(
        @TempDir dir: Path,
    ) {
        val classes =
            listOf(
                KotlinLibraryConvention::class.java,
                AndroidLibraryConvention::class.java,
                QualityConvention::class.java,
            )
        val reports =
            permutations(classes).map { order ->
                val p = newProject(dir)
                p.configurations.create("custom")
                p.dependencies.add("custom", "org.example:lib:1.+")
                order.forEach { p.pluginManager.apply(it) }
                ext(p).renderReport()
            }
        assertEquals(6, reports.size)
        assertEquals(1, reports.toSet().size)
        assertTrue(reports.first().contains("[violation]"))
    }

    @JTest
    fun extensionLimitsSources(
        @TempDir dir: Path,
    ) {
        val p = newProject(dir)
        val e = ConventionsExtension.ensure(p)
        assertEquals(e, ConventionsExtension.ensure(p))
        assertThrows<ConventionException> { e.contribute(" ") { emptyList() } }
        for (i in 1..100) {
            e.contribute("s$i") { emptyList() }
        }
        e.contribute("s1") { emptyList() }
        assertEquals(
            "too_many_sources",
            assertThrows<ConventionException> { e.contribute("extra") { emptyList() } }.code,
        )
    }

    private fun <T> permutations(items: List<T>): List<List<T>> =
        if (items.size <= 1) {
            listOf(items)
        } else {
            items.flatMap { head -> permutations(items - head).map { listOf(head) + it } }
        }
}
