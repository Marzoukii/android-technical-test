plugins {
    id("leboncoin.android.library")
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "fr.leboncoin.core.data"
}

dependencies {
    api(project(":core:network"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
