import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "fr.leboncoin.core.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    // Lets JVM tests run code that writes to the Android log.
    testOptions.unitTests.isReturnDefaultValues = true
}

kotlin {
    compilerOptions.jvmTarget = JvmTarget.JVM_11
}

// This module has no instrumented tests: connectedDebugAndroidTest would fail on it.
androidComponents {
    beforeVariants { it.androidTest.enable = false }
}

dependencies {
    implementation(project(":core:database"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(libs.retrofit.core)
    implementation(libs.kotlin.serialization.json)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
