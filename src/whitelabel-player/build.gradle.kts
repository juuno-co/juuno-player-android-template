plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.whitelabel.player.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.whitelabel.player.android"
        minSdk = 21
        targetSdk = 35
        versionCode = 29
        versionName = "1.0.22"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            ndk {
                debugSymbolLevel = "FULL"
                abiFilters += listOf("armeabi-v7a", "arm64-v8a")
            }
        }

        debug {
            // No ABI restriction for easier emulator testing
        }
    }

    // DataBinding and ViewBinding not needed - app modules just extend core classes
    // buildFeatures {
    //     viewBinding = true
    //     dataBinding = true
    // }

    // Custom APK naming
    // Note: AGP does not provide a fully public API for APK renaming as of AGP 8.x.
    // Using BaseVariantOutputImpl is the most practical approach until AGP provides
    // a stable public API. This is a widely-used pattern in the Android community.
    applicationVariants.all {
        val variant = this
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            var apkName = "WhiteLabelPlayer-"
            val buildType = variant.buildType.name
            if (buildType.isNotEmpty()) {
                apkName += "$buildType-"
            }
            apkName += "v${variant.versionCode}"
            apkName += "_${variant.versionName}"
            apkName += ".apk"
            output.outputFileName = apkName
        }
    }
}

dependencies {
    // Core library module
    implementation(project(":core"))

    // AndroidX dependencies (needed because core exposes them in its API)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.leanback:leanback:1.0.0")
    implementation("androidx.fragment:fragment-ktx:1.8.2")

    // RoundedImageView (used in layouts)
    implementation("com.makeramen:roundedimageview:2.3.0")
}
