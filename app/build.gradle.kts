plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.fridgeguard.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.fridgeguard.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "3.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.workmanager)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}