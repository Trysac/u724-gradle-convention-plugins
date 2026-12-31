package io.github.trysac.gradle_convention_plugins

/** Reaches members of foreign extensions (Kotlin, Android) by name, without compiling against them. */
public object ExtensionAdapter {
    /**
     * Reads the property [property] of [target] through its getter.
     *
     * @throws ConventionException when the getter is missing or returns null
     */
    public fun get(
        target: Any,
        property: String,
    ): Any = getOrNull(target, property) ?: throw ConventionException("member_null", "property '$property' is null")

    /**
     * Reads the property [property] of [target] through its getter; an unset property gives null.
     *
     * @throws ConventionException when the getter is missing
     */
    public fun getOrNull(
        target: Any,
        property: String,
    ): Any? {
        val name = "get" + capitalize(property)
        val method =
            target.javaClass.methods.firstOrNull { it.name == name && it.parameterCount == 0 }
                ?: throw ConventionException("member_missing", "property '$property' has no getter")
        return method.invoke(target)
    }

    /**
     * Writes [value] to the property [property] of [target] through a compatible setter.
     *
     * @throws ConventionException when no setter accepts the value
     */
    public fun set(
        target: Any,
        property: String,
        value: Any,
    ) {
        val name = "set" + capitalize(property)
        val method =
            target.javaClass.methods.firstOrNull {
                it.name == name && it.parameterCount == 1 &&
                    it.parameterTypes[0]
                        .kotlin.javaObjectType
                        .isInstance(value)
            } ?: throw ConventionException("setter_missing", "property '$property' has no compatible setter")
        method.invoke(target, value)
    }

    /**
     * Calls the method [name] of [target] with the single argument [argument].
     *
     * @throws ConventionException when no method accepts the argument
     */
    public fun call(
        target: Any,
        name: String,
        argument: Any,
    ) {
        val method =
            target.javaClass.methods.firstOrNull {
                it.name == name && it.parameterCount == 1 && it.parameterTypes[0].isInstance(argument)
            } ?: throw ConventionException("member_missing", "method '$name' does not accept the argument")
        method.invoke(target, argument)
    }

    private fun capitalize(property: String): String = property.replaceFirstChar { it.uppercase() }
}
