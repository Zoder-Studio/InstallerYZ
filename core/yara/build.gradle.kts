import java.io.File

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

dependencies {
    implementation(project(":core:models"))
    implementation(project(":core:common"))
    implementation(project(":core:security"))
    implementation(libs.kotlinx.coroutines.android)
}

android {
    namespace = "com.installeryz.core.yara"
    compileSdk = 35
    defaultConfig {
        minSdk = 28
        targetSdk = 35
        ndk {
            // ABI filters configured via splits block in app module
        }
    }
    buildTypes {
        release {
        }
    }
    externalNativeBuild {
        cmake {
            path = File("CMakeLists.txt")
            version = "3.22.1"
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
