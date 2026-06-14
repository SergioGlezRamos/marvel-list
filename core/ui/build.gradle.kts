plugins {
    alias(libs.plugins.marvellist.android.library)
    alias(libs.plugins.marvellist.compose)
}

android {
    namespace = "com.marvellist.core.ui"
}

dependencies {
    implementation(project(":core:domain"))
}
