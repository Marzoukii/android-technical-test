import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/** A screen module: Compose, Spark, Hilt, and the domain as its only project dependency. */
class AndroidFeaturePlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        listOf(
            "leboncoin.android.library",
            "org.jetbrains.kotlin.plugin.compose",
            "com.google.devtools.ksp",
            "com.google.dagger.hilt.android",
        ).forEach(pluginManager::apply)

        extensions.getByType<LibraryExtension>().buildFeatures.compose = true

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        fun library(alias: String) = libs.findLibrary(alias).get()

        dependencies {
            "implementation"(project(":core:domain"))
            "implementation"(platform(library("androidx-compose-bom")))
            "implementation"(library("androidx-ui"))
            "implementation"(library("androidx-ui-tooling-preview"))
            "implementation"(library("androidx-lifecycle-runtime-compose"))
            "implementation"(library("androidx-hilt-lifecycle-viewmodel-compose"))
            "implementation"(platform(library("spark-bom")))
            "implementation"(library("spark"))
            "implementation"(library("coil-compose"))
            "implementation"(library("hilt-android"))
            "ksp"(library("hilt-compiler"))
            "debugImplementation"(library("androidx-ui-tooling"))
            "debugImplementation"(library("androidx-ui-test-manifest"))

            "testImplementation"(library("junit"))
            "testImplementation"(library("kotlinx-coroutines-test"))
            "testImplementation"(library("turbine"))
            "androidTestImplementation"(platform(library("androidx-compose-bom")))
            "androidTestImplementation"(library("androidx-ui-test-junit4"))
            "androidTestImplementation"(library("androidx-test-runner"))
            // Compose brings an older version that crashes on recent Android releases.
            "androidTestImplementation"(library("androidx-espresso-core"))
        }
    }
}
