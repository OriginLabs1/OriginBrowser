import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing is supplied by the environment. Keys never live in the repository.
val keystorePath = System.getenv("ORIGIN_KEYSTORE_PATH")
val keystorePassword = System.getenv("ORIGIN_KEYSTORE_PASSWORD")
val keyAliasEnv = System.getenv("ORIGIN_KEY_ALIAS")
val keyPasswordEnv = System.getenv("ORIGIN_KEY_PASSWORD")

android {
    namespace = "cc.origin.browser"
    compileSdk = 37
    compileSdkMinor = 2
    ndkVersion = "27.3.13750724"

    defaultConfig {
        applicationId = "cc.origin.browser"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.1-alpha"

        // GeckoView 161 ships arm64-v8a and x86_64. Public alpha targets phones.
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    androidResources {
        localeFilters += listOf("en")
    }

    signingConfigs {
        if (!keystorePath.isNullOrBlank() && !keystorePassword.isNullOrBlank()) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAliasEnv ?: "origin"
                keyPassword = keyPasswordEnv ?: keystorePassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // Origin is distributed outside app stores. Do not embed Play dependency metadata.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        jniLibs {
            // Compress native libs in the APK for much smaller downloads. They are extracted on install.
            useLegacyPackaging = true
            // No NDK host toolchain on this builder; keep Gecko's shipped symbols as-is.
            keepDebugSymbols += "**/*.so"
        }
        resources {
            excludes += setOf(
                "META-INF/LICENSE.md",
                "META-INF/LICENSE-notice.md",
            )
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    // Release is assembled by CI and on constrained hosts; lint runs as its own job.
    lint {
        checkReleaseBuilds = false
    }
}

// Deliberately small: Compose for the UI, GeckoView for the web, and nothing else.
// No navigation, DI, image-loading, analytics, or Play Services libraries.
dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")

    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    implementation("org.mozilla.geckoview:geckoview-arm64-v8a:161.0.20261130185826")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
