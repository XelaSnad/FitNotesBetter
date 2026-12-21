import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("app.cash.paparazzi")
    id("com.google.devtools.ksp")
}

// Release signing: read from the file named by -PkeystoreProperties=<path> (or the KEYSTORE_PROPERTIES env var).
// The keystore is never committed. Without it the release build falls back to the debug key.
val keystorePropsFile: File? = (findProperty("keystoreProperties") as String? ?: System.getenv("KEYSTORE_PROPERTIES"))?.let(::File)
val keystoreProps = Properties().apply { keystorePropsFile?.takeIf { it.exists() }?.inputStream()?.use { load(it) } }

android {
    namespace = "com.fitnotesbetter.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.fitnotesbetter.app"
        minSdk = 26 // java.time in core needs API 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.5.2"
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // Optimised build for real use: R8 shrinking and no debug overhead. Compose runs several times slower in
        // a debug build, so use this one on a phone. It is signed with the debug key so it installs without setup.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    implementation(project(":core"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.documentfile:documentfile:1.0.1")
}
