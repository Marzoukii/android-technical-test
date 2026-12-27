plugins {
    id("leboncoin.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "fr.leboncoin.feature.details"
}

dependencies {
    implementation(libs.kotlin.serialization.json)
}
