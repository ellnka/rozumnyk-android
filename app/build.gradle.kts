plugins {
    id("com.android.application")
}

// Ключ підпису для Google Play передається через змінні середовища
// (локально або з секретів GitHub Actions). Без них release-збірка буде непідписана.
val keystorePath: String? = System.getenv("ROZUMNYK_KEYSTORE")

android {
    namespace = "ua.olimpiady.rozumnyk"
    compileSdk = 36

    defaultConfig {
        applicationId = "ua.olimpiady.rozumnyk"
        minSdk = 26
        targetSdk = 36
        // Кожне завантаження в Google Play потребує більшого versionCode.
        versionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
        versionName = "1.0"
    }

    signingConfigs {
        keystorePath?.let { path ->
            create("release") {
                storeFile = file(path)
                storePassword = System.getenv("ROZUMNYK_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ROZUMNYK_KEY_ALIAS")
                keyPassword = System.getenv("ROZUMNYK_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
