package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency

/** Rejects dynamic dependency versions such as `1.+` or `latest.release`. */
public class QualityConvention : Plugin<Project> {
    override fun apply(project: Project) {
        val ext = ConventionsExtension.ensure(project)
        ext.contribute("quality.dependencies") { ConventionCheck.findDynamic(declared(project)) }
        project.afterEvaluate { verify(it) }
    }

    /** Checks of this convention. */
    public companion object {
        private const val MAX_LISTED: Int = 10

        /** The external dependencies declared in every configuration of [project]. */
        public fun declared(project: Project): List<DeclaredDependency> =
            project.configurations.flatMap { conf ->
                conf.dependencies.withType(ExternalModuleDependency::class.java).map {
                    DeclaredDependency(conf.name, it.group.orEmpty(), it.name, it.version.orEmpty())
                }
            }

        /**
         * Checks the dependencies of [project].
         *
         * @throws ConventionException listing coordinates and configuration of each dynamic version
         */
        public fun verify(project: Project) {
            val dynamic = declared(project).filter { ConventionCheck.isDynamicVersion(it.version) }
            if (dynamic.isNotEmpty()) {
                val listed =
                    dynamic
                        .take(
                            MAX_LISTED,
                        ).joinToString("; ") { "${it.coordinates} in configuration '${it.configuration}'" }
                val more = if (dynamic.size > MAX_LISTED) " and ${dynamic.size - MAX_LISTED} more" else ""
                throw ConventionException("dynamic_version", "dynamic versions are not allowed: $listed$more")
            }
        }
    }
}
