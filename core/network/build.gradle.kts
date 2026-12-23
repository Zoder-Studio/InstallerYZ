plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

dependencies {
    implementation(project(":core:models"))
    implementation(project(":core:common"))
    implementation(libs.okhttp)
    implementation(libs.okhttpLogging)
    implementation(libs.kotlinx.coroutines.android)
}

android {
    namespace = "com.installeryz.core.network"
    compileSdk = 35
    defaultConfig {
        minSdk = 28
        targetSdk = 35
    }
    buildTypes {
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
        compose = false
    }
}
