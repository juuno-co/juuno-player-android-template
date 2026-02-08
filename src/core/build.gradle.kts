plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "co.juuno.player.android"
    compileSdk = 35

    defaultConfig {
        minSdk = 21
        targetSdk = 35

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        // Disable BuildConfig to avoid conflicts with app modules
        buildConfig = false
    }

    // DataBinding and ViewBinding removed - core uses findViewById
    // buildFeatures {
    //     viewBinding = true
    //     dataBinding = true
    // }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.leanback:leanback:1.0.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.work:work-runtime-ktx:2.8.1")
    implementation("com.github.bumptech.glide:glide:4.11.0")
    implementation("com.makeramen:roundedimageview:2.3.0")
    implementation("com.github.harrisonsj:KProgressHUD:1.1")

    // Firebase Crashlytics for crash reporting.
    implementation("com.google.firebase:firebase-crashlytics-ktx:19.4.3")
    implementation("com.google.firebase:firebase-analytics-ktx:22.4.0")
}
