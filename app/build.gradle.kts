plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.windroid.launcher"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.windroid.launcher"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "2.0.0-root"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}

dependencies {
    implementation(project(":core-ui"))
    implementation(project(":core-data"))
    implementation(project(":core-root"))
    implementation(project(":feature-launcher"))
    implementation(project(":feature-settings"))
    implementation(project(":feature-files"))
    implementation(project(":feature-dialer"))
    implementation(project(":feature-messaging"))
    implementation(project(":feature-wifi"))
    implementation(project(":feature-hotspot"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
