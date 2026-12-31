package io.github.trysac.gradle_convention_plugins

/** Outcome of one convention check. */
public enum class FindingStatus {
    /** The module has the conventional value. */
    APPLIED,

    /** The module chose another value than the convention. */
    OVERRIDDEN,

    /** The module breaks a rule. */
    VIOLATION,
}

/** One line of the convention report. */
public data class ConventionFinding(
    /** What was checked. */
    val key: String,
    /** Result of the check. */
    val status: FindingStatus,
    /** The conventional value. */
    val expected: String,
    /** The value found in the module. */
    val actual: String,
    /** Optional explanation. */
    val detail: String = "",
) {
    /** Renders the finding as one text line. */
    public fun render(): String =
        buildString {
            append(key).append(" [").append(status.name.lowercase()).append("] expected=")
            append(expected).append(" actual=").append(actual)
            if (detail.isNotEmpty()) {
                append(" (").append(detail).append(')')
            }
        }
}
