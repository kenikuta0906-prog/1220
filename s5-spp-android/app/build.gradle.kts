plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.s5spp.tester"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.s5spp.tester"
        minSdk = 26
        targetSdk = 35
        val ciRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
        val propVersionCode = (project.findProperty("appVersionCode") as String?)?.toIntOrNull()
        val propVersionName = project.findProperty("appVersionName") as String?
        versionCode = propVersionCode ?: ciRunNumber?.let { 100 + it } ?: 1
        versionName = propVersionName ?: ciRunNumber?.let { "1.0.$it" } ?: "1.0.0"
    }

    signingConfigs {
        val envStorePath = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
        val keystoreFile = if (envStorePath != null) file(envStorePath) else file("debug.keystore")
        val keystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() } ?: "android"
        val keystoreAlias = System.getenv("ANDROID_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "androiddebugkey"
        val keystoreKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")?.takeIf { it.isNotBlank() } ?: "android"

        if (keystoreFile.exists()) {
            getByName("debug") {
                storeFile = keystoreFile
                storePassword = keystorePassword
                keyAlias = keystoreAlias
                keyPassword = keystoreKeyPassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // No external third-party libraries (pure Android SDK + Kotlin stdlib)
}
