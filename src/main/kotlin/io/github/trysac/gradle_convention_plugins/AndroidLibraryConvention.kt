package io.github.trysac.gradle_convention_plugins

import org.gradle.api.Plugin
import org.gradle.api.Project

/** Configures compileSdk, minSdk and namespace once `com.android.library` is applied. */
public class AndroidLibraryConvention : Plugin<Project> {
    override fun apply(project: Project) {
        val ext = ConventionsExtension.ensure(project)
        project.pluginManager.withPlugin(ANDROID_PLUGIN_ID) { AndroidSupport.configure(project, ext) }
        project.afterEvaluate { verify(it) }
    }

    /** Constants and checks of this convention. */
    public companion object {
        /** Id of the Android library plugin. */
        public const val ANDROID_PLUGIN_ID: String = "com.android.library"

        /**
         * Checks that the Android library plugin is applied to [project].
         *
         * @throws ConventionException naming the plugin when it is missing
         */
        public fun verify(project: Project) {
            if (!project.pluginManager.hasPlugin(ANDROID_PLUGIN_ID)) {
                throw ConventionException(
                    "android_plugin_missing",
                    "io.github.trysac.android-library requires the plugin " +
                        "'$ANDROID_PLUGIN_ID' on project '${project.path}'",
                )
            }
        }
    }
}
