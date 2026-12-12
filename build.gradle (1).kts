plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.profaj.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.profaj.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        // Endereço onde a app web ProFAJ está publicada (HTTPS). Pode ser alterado depois na app.
        val appUrl = (project.findProperty("profajUrl") as String?) ?: "https://SEU-DOMINIO.vercel.app/"
        buildConfigField("String", "DEFAULT_URL", "\"$appUrl\"")
    }
    buildFeatures { buildConfig = true }
    buildTypes {
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
}
