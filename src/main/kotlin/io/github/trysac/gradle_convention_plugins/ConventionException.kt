package io.github.trysac.gradle_convention_plugins

/** Base error of this library; [code] is a stable machine-readable identifier. */
public class ConventionException(
    /** Stable machine-readable error code. */
    public val code: String,
    message: String,
) : IllegalArgumentException(message)
