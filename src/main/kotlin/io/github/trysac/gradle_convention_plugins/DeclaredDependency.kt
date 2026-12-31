package io.github.trysac.gradle_convention_plugins

/** A dependency declared by a module in [configuration]; an absent group or version is empty. */
public data class DeclaredDependency(
    /** Name of the configuration that declares the dependency. */
    val configuration: String,
    /** Group of the dependency. */
    val group: String,
    /** Name of the dependency. */
    val name: String,
    /** Requested version. */
    val version: String,
) {
    /** The `group:name:version` coordinates. */
    public val coordinates: String get() = "$group:$name:$version"
}
