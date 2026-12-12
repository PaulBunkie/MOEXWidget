import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp") version "1.9.20-1.0.14"
}

val versionPropsFile = file("version.properties")
val versionProps = Properties().apply {
    if (versionPropsFile.exists()) {
        FileInputStream(versionPropsFile).use { load(it) }
    } else {
        setProperty("VERSION_CODE", "5")
        setProperty("VERSION_NAME", "1.2")
        FileOutputStream(versionPropsFile).use { store(it, "Version Properties") }
    }
}

val isReleaseTask = gradle.startParameter.taskNames.any { task ->
    task.contains("release", ignoreCase = true)
}

var currentVersionCode = (versionProps.getProperty("VERSION_CODE") ?: "5").toInt()
var currentVersionName = versionProps.getProperty("VERSION_NAME") ?: "1.2"

if (isReleaseTask) {
    currentVersionCode += 1
    versionProps.setProperty("VERSION_CODE", currentVersionCode.toString())
    FileOutputStream(versionPropsFile).use {
        versionProps.store(it, "Auto-incremented on release build")
    }
}

android {
    namespace = "com.moex.widget"
    compileSdk = 35

    signingConfigs {
        create("release") {
            storeFile = file("C:/Users/Владелец/Documents/Android Keystore/MOEXWidget")
            storePassword = "password"
            keyAlias = "MOEXWidget"
            keyPassword = "password"
        }
    }

    defaultConfig {
        applicationId = "com.stock.crypto.widget"
        minSdk = 26
        targetSdk = 35
        versionCode = currentVersionCode
        versionName = currentVersionName
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    // Room for persistent candle history
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
}
