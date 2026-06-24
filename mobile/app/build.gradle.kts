plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.elmazraa.archiveapp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.elmazraa.archiveapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // 🌐 Retrofit + OkHttp (appels API)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.retrofit.converter.scalars)
    implementation(libs.okhttp.logging)


    // ⚡ Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // 🧭 Navigation Compose
    implementation(libs.androidx.navigation.compose)

    // 💾 DataStore (sauvegarde token)
    implementation(libs.androidx.datastore.preferences)

    // 📷 CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // 🔍 ML Kit Barcode Scanner
    implementation(libs.mlkit.barcode.scanning)

    // 🖼️ Coil (chargement d'images)
    implementation(libs.coil.compose)

    // ✅ ViewModel + Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // 🔐 Biométrie (empreinte digitale / face)
    implementation("androidx.biometric:biometric:1.2.0-alpha05")
}