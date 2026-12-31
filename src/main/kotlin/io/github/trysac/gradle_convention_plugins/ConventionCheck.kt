package io.github.trysac.gradle_convention_plugins

/** Rule engine of the conventions; it uses no Gradle type. */
public object ConventionCheck {
    /** Longest accepted key or version, in characters. */
    public const val MAX_TEXT_LENGTH: Int = 200

    /** Largest accepted number of dependencies or findings. */
    public const val MAX_ENTRIES: Int = 10_000

    /**
     * Compares [expected] with [actual]: applied when equal, overridden otherwise.
     *
     * @throws ConventionException when the key is blank or a text is too long
     */
    public fun compare(
        key: String,
        expected: String,
        actual: String,
    ): ConventionFinding {
        requireText("key", key)
        requireLength("expected", expected)
        requireLength("actual", actual)
        val status = if (expected == actual) FindingStatus.APPLIED else FindingStatus.OVERRIDDEN
        return ConventionFinding(key, status, expected, actual)
    }

    /**
     * Tells whether [version] is dynamic: `1.+`, `latest.release`, `latest` or a range.
     *
     * Only a `+` at the end makes a prefix version; `1.0+build` is a fixed version with build metadata.
     *
     * @throws ConventionException when the version is too long
     */
    public fun isDynamicVersion(version: String): Boolean {
        requireLength("version", version)
        val v = version.trim()
        return v.endsWith('+') || v == "latest" || v.startsWith("latest.") || (v.isNotEmpty() && v[0] in "[](")
    }

    /**
     * Returns one violation per dependency with a dynamic version.
     *
     * @throws ConventionException when there are too many dependencies or a version is too long
     */
    public fun findDynamic(dependencies: List<DeclaredDependency>): List<ConventionFinding> {
        requireSize(dependencies.size)
        val found =
            dependencies.filter { isDynamicVersion(it.version) }.map {
                ConventionFinding(
                    "dependency:${it.configuration}:${it.group}:${it.name}",
                    FindingStatus.VIOLATION,
                    "fixed version",
                    it.version,
                    "dynamic version in configuration '${it.configuration}'",
                )
            }
        return normalize(found)
    }

    /**
     * Removes duplicates and sorts [findings], so the order of the input never matters.
     *
     * @throws ConventionException when there are too many findings
     */
    public fun normalize(findings: List<ConventionFinding>): List<ConventionFinding> {
        requireSize(findings.size)
        return findings.distinct().sortedWith(
            compareBy<ConventionFinding>({ it.key }, { it.status }, { it.expected }, { it.actual }, { it.detail }),
        )
    }

    /** Renders the normalized [findings], one per line. */
    public fun render(findings: List<ConventionFinding>): String =
        normalize(findings).joinToString("\n") { it.render() }

    internal fun requireText(
        label: String,
        value: String,
    ) {
        if (value.isBlank()) {
            throw ConventionException("blank_input", "$label is blank")
        }
        requireLength(label, value)
    }

    internal fun requireLength(
        label: String,
        value: String,
    ) {
        if (value.length > MAX_TEXT_LENGTH) {
            throw ConventionException("input_too_long", "$label exceeds $MAX_TEXT_LENGTH characters")
        }
    }

    private fun requireSize(size: Int) {
        if (size > MAX_ENTRIES) {
            throw ConventionException("too_many_entries", "more than $MAX_ENTRIES entries")
        }
    }
}
