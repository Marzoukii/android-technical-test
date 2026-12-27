import com.android.build.api.dsl.CommonExtension
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.HasAndroidTestBuilder
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

private const val COMPILE_SDK = 36
private const val MIN_SDK = 24
internal const val TARGET_SDK = 35

/** Settings shared by every Android module. */
internal fun Project.configureAndroid(android: CommonExtension<*, *, *, *, *, *>) {
    android.apply {
        compileSdk = COMPILE_SDK
        defaultConfig.minSdk = MIN_SDK
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }
        defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Lets JVM tests run code that writes to the Android log.
        testOptions.unitTests.isReturnDefaultValues = true
    }
    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
    }
    // A module without instrumented tests would make connectedDebugAndroidTest fail.
    val hasInstrumentedTests = file("src/androidTest").exists()
    extensions.configure<AndroidComponentsExtension<*, *, *>>("androidComponents") {
        beforeVariants { variant ->
            if (variant is HasAndroidTestBuilder && !hasInstrumentedTests) variant.androidTest.enable = false
        }
    }
}
