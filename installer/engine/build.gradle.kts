plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    
}

dependencies {
    implementation(project(":core:database"))
    implementation(project(":core:models"))
    implementation(project(":core:domain"))
    implementation(project(":core:security"))
    implementation(project(":core:yara"))
    implementation(project(":installer:provider:api"))
    implementation(project(":installer:provider:manager"))
    implementation(project(":pkg:resolution"))
    implementation(project(":pkg:downloading"))
    implementation(project(":pkg:storage"))
    implementation(project(":pkg:analysis"))
    implementation(project(":pkg:bundle"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.24")
}

android {
    namespace = "com.installeryz.installer.engine"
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
