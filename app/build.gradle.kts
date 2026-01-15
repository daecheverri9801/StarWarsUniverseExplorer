plugins {
    alias(libs.plugins.android.application) // Usa el alias del toml
    alias(libs.plugins.kotlin.android)      // Usa el alias del toml
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.starwarsuniverseexplorer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.starwarsuniverseexplorer"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

//    composeOptions {
//        kotlinCompilerExtensionVersion = "1.5.15"
//    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // ----------------------------
    // Jetpack Compose (BOM)
    // ----------------------------
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation("androidx.compose.material:material")
    implementation(libs.androidx.compose.material3)
    implementation("com.google.accompanist:accompanist-swiperefresh:0.34.0")

    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // ----------------------------
    // Navigation Compose
    // ----------------------------
    implementation("androidx.navigation:navigation-compose:2.8.5") // Versión estable recomendada

    // ----------------------------
    // Kotlin Coroutines
    // ----------------------------
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // ----------------------------
    // Retrofit + Converter
    // ----------------------------
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}