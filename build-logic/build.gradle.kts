plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "leboncoin.android.application"
            implementationClass = "AndroidApplicationPlugin"
        }
        register("androidFeature") {
            id = "leboncoin.android.feature"
            implementationClass = "AndroidFeaturePlugin"
        }
        register("androidLibrary") {
            id = "leboncoin.android.library"
            implementationClass = "AndroidLibraryPlugin"
        }
    }
}
