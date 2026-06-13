plugins {
    alias(libs.plugins.marvellist.android.application)
    alias(libs.plugins.marvellist.compose)
    alias(libs.plugins.marvellist.hilt)
}

android {
    namespace = "com.marvellist"

    defaultConfig {
        applicationId = "com.marvellist"
        versionCode = 3
        versionName = "2.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:ui"))
    implementation(project(":feature:about"))
    implementation(project(":feature:characters"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
}
