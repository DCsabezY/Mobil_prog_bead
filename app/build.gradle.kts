plugins {
    alias(libs.plugins.android.application)
    // KSP generálja a Room DAO-k implementációját (a minta kapt-ja helyett).
    // Az AGP 9 beépített Kotlin-támogatása miatt nem kell külön kotlin-android plugin.
    alias(libs.plugins.ksp)
}

android {
    namespace = "hu.ilq2ox.gepnaplo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "hu.ilq2ox.gepnaplo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        // A minta kotlin-android-extensions (synthetic) megoldása helyett
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
