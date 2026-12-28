import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    // Composition root: depends on every feature and installer module
    implementation(project(":core:models"))
    implementation(project(":core:domain"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:network"))
    implementation(project(":core:security"))
    implementation(project(":feature:home"))
    implementation(project(":feature:installation"))
    implementation(project(":feature:appmanager"))
    implementation(project(":feature:downloads"))
    implementation(project(":feature:updates"))
    implementation(project(":feature:backup"))
    implementation(project(":feature:repositories"))
    implementation(project(":feature:securitycenter"))
    implementation(project(":feature:settings"))
    implementation(project(":installer:engine"))
    implementation(project(":installer:provider:manager"))
    implementation(project(":installer:provider:nativeprovider"))
    implementation(project(":pkg:analysis"))
    implementation(project(":pkg:resolution"))
    implementation(project(":pkg:downloading"))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.composeUi)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
}

android {
    namespace = "com.installeryz.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.installeryz.app"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables {
            useSupportLibrary = true
        }
        ndk {
            // ABI filters configured via splits block below
        }
    }
    // Build both universal and ABI-specific APKs
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            isUniversalApk = true
        }
    }
    buildTypes {
        debug {
        }
        release {
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerArgs += "-Xskip-metadata-version-check"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    // Signing configuration - reads from environment variables or local.properties
    signingConfigs {
        create("release") {
            if (project.hasProperty("releaseStoreFile")) {
                storeFile = File(project.property("releaseStoreFile").toString())
                storePassword = project.property("releaseStorePassword").toString()
                keyAlias = project.property("releaseKeyAlias").toString()
                keyPassword = project.property("releaseKeyPassword").toString()
            }
        }
    }
}
