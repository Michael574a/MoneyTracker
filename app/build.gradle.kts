plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.moneytracker"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.moneytracker"
        minSdk = 33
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
}


dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.room.common.jvm)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    //implementation("com.squareup.retrofit2:retrofit:3.0.0")
    //implementation("com.squareup.retrofit2:converter-gson:3.0.0")
// Room para SQLite
    implementation("androidx.room:room-runtime:2.8.4")
    // CORRECT: Use 'annotationProcessor' for Java projects
    annotationProcessor("androidx.room:room-compiler:2.8.4")

    // Retrofit para API
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // MPAndroidChart para gráficos

    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Material Design
    implementation("com.google.android.material:material:1.12.0")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}