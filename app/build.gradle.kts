plugins {
    id("com.android.application")
}

android {
    namespace = "com.etherealnymph.dimtap"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.etherealnymph.dimtap.next"
        minSdk = 29
        targetSdk = 34
        versionCode = 4
        versionName = "1.1.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

// Native Android only.
