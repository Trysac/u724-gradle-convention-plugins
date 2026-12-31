package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Project
import org.gradle.api.provider.Property

/** The `conventions { }` extension; every value is a lazy [Property]. */
public abstract class ConventionsExtension {
    /** Java toolchain version. */
    public abstract val javaVersion: Property<Int>

    /** Whether Kotlin warnings are errors. */
    public abstract val warningsAsErrors: Property<Boolean>

    /** Android compile SDK. */
    public abstract val compileSdk: Property<Int>

    /** Android minimum SDK. */
    public abstract val minSdk: Property<Int>

    /** Android namespace; not set means the module chooses it. */
    public abstract val namespace: Property<String>

    private val sources = LinkedHashMap<String, () -> List<ConventionFinding>>()

    /** Registers a source of findings under [id]; a second registration of the same id is ignored. */
    public fun contribute(
        id: String,
        supplier: () -> List<ConventionFinding>,
    ) {
        ConventionCheck.requireText("id", id)
        if (id !in sources && sources.size >= MAX_SOURCES) {
            throw ConventionException("too_many_sources", "more than $MAX_SOURCES finding sources")
        }
        sources.putIfAbsent(id, supplier)
    }

    /** The normalized findings of every source, evaluated now. */
    public fun report(): List<ConventionFinding> = ConventionCheck.normalize(sources.values.flatMap { it() })

    /** The report as text. */
    public fun renderReport(): String = ConventionCheck.render(report())

    /** Names and defaults of the extension. */
    public companion object {
        /** Name of the extension. */
        public const val NAME: String = "conventions"

        /** Name of the report task. */
        public const val REPORT_TASK: String = "conventionReport"

        /** Default Java version. */
        public const val DEFAULT_JAVA_VERSION: Int = 21

        /** Default Android compile SDK. */
        public const val DEFAULT_COMPILE_SDK: Int = 34

        /** Default Android minimum SDK. */
        public const val DEFAULT_MIN_SDK: Int = 24

        private const val MAX_SOURCES: Int = 100

        /** Returns the extension of [project], creating it with its defaults and the report task if needed. */
        public fun ensure(project: Project): ConventionsExtension {
            val existing = project.extensions.findByType(ConventionsExtension::class.java)
            if (existing != null) {
                return existing
            }
            val created = project.extensions.create(NAME, ConventionsExtension::class.java)
            created.javaVersion.convention(DEFAULT_JAVA_VERSION)
            created.warningsAsErrors.convention(true)
            created.compileSdk.convention(DEFAULT_COMPILE_SDK)
            created.minSdk.convention(DEFAULT_MIN_SDK)
            project.tasks.register(REPORT_TASK) { task ->
                task.group = "verification"
                task.description = "Lists every deviation from the build conventions."
                task.doLast { it.logger.lifecycle(created.renderReport()) }
            }
            return created
        }
    }
}
