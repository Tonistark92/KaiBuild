import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}
val properties = Properties()
val configFile = listOf("config", "Config")
    .map { project.rootProject.file(it) }
    .firstOrNull { it.canRead() }
if (configFile != null) {
    properties.load(FileInputStream(configFile))
}

// Also read local.properties, so keys placed there are picked up too
val localProperties = Properties()
project.rootProject.file("local.properties").takeIf { it.canRead() }?.let { file ->
    FileInputStream(file).use { localProperties.load(it) }
}
fun configValue(name: String, defaultValue: String = "https://localhost/"): String =
    (
            localProperties.getProperty(name)
                ?: properties.getProperty(name)
                ?: providers.gradleProperty(name).orNull
            )
        ?.trim()
        ?.removeSurrounding("\"")
        ?.takeIf { it.isNotEmpty() }
        ?: defaultValue.takeIf { it.isNotEmpty() }
        ?: throw GradleException(
            "$name is missing. Add $name to local.properties, config, or gradle.properties."
        )

fun configString(name: String): String {
    val value = configValue(name)
    return "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""
}

android {
    namespace = "tech.techouse.kaibuild.core"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "REMOTE_URL", configString("REMOTE_URL"))
        buildConfigField("String", "DEBUG_REMOTE_URL", configString("DEBUG_REMOTE_URL"))
        buildConfigField("String", "KAIBUILD_DATASTORE_NAME","\"kaibuild_datastore\""
        )
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false

            buildConfigField(
                "String",
                "REMOTE_URL",
                configString("REMOTE_URL")
            )

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        debug {
            buildConfigField(
                "String",
                "REMOTE_URL",
                configString("DEBUG_REMOTE_URL")
            )
        }
    }


    buildFeatures {
        buildConfig = true
        compose = true
    }

}

dependencies {
    // Design System
//    api(project(":designsystem"))

    // AndroidX
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.material3.window.size.class1)
    implementation(libs.androidx.core.ktx)
    implementation(libs.datastore.preferences.core)

    // Material
    implementation(libs.material)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.material.icons)
    // Foldable devices and window layout information
    implementation(libs.androidx.window)

    // Window size classes and breakpoint calculations
    implementation(libs.androidx.window.core)


    // Images & lottie
    api(libs.coil.compose)
    implementation(libs.lottie.compose)

    // Media3
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)

    // Google Sign-In
    implementation(libs.androidx.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)

    // Dependency Injection — Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.androidx.compose.foundation)

    // Preferences — DataStore
    api(libs.datastore.preferences.core)
    api(libs.datastore.preferences)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlin.coroutines.adapter)
    api(libs.logging.interceptor)

    // JSON
    api(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.serialization.converter)
    implementation(libs.converter.gson)
    implementation(libs.gson)

    // Room
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.paging)

    // Paging 3
    implementation(libs.paging.common)
    api(libs.paging.compose)

    // Unit Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)

    // Android Testing
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Debug
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}