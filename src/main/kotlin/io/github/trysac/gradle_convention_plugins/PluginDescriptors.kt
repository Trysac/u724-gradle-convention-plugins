package io.github.trysac.gradle_convention_plugins

import java.nio.file.Files
import java.nio.file.Path

/** Plugin ids with their implementation classes and the text of their `META-INF/gradle-plugins` descriptors. */
public object PluginDescriptors {
    /** Plugin id to implementation class name. */
    public val ids: Map<String, String> =
        linkedMapOf(
            "io.github.trysac.kotlin-library" to KotlinLibraryConvention::class.java.name,
            "io.github.trysac.android-library" to AndroidLibraryConvention::class.java.name,
            "io.github.trysac.quality" to QualityConvention::class.java.name,
        )

    /**
     * Path of the descriptor of plugin [id] inside a jar.
     *
     * @throws ConventionException for an unknown id
     */
    public fun descriptorPath(id: String): String {
        classFor(id)
        return "META-INF/gradle-plugins/$id.properties"
    }

    /**
     * Content of the descriptor of plugin [id].
     *
     * @throws ConventionException for an unknown id
     */
    public fun descriptorText(id: String): String = "implementation-class=${classFor(id)}\n"

    /** Writes every descriptor below [root] and returns the written paths. */
    public fun writeAll(root: Path): List<Path> =
        ids.keys.map { id ->
            val target = root.resolve(descriptorPath(id))
            Files.createDirectories(target.parent)
            Files.writeString(target, descriptorText(id))
            target
        }

    private fun classFor(id: String): String =
        ids[id] ?: throw ConventionException("unknown_plugin_id", "no convention plugin has the requested id")
}
