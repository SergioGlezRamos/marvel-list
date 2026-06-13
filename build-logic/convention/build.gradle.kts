plugins {
    `kotlin-dsl`
}

group = "com.marvellist.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "marvellist.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "marvellist.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("compose") {
            id = "marvellist.compose"
            implementationClass = "ComposeConventionPlugin"
        }
        register("feature") {
            id = "marvellist.feature"
            implementationClass = "FeatureConventionPlugin"
        }
        register("hilt") {
            id = "marvellist.hilt"
            implementationClass = "HiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = "marvellist.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
    }
}
