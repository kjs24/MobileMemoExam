plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.mobilememo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mobilememo"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }
}

configurations.configureEach {
    resolutionStrategy.force(
        "androidx.compose.animation:animation:1.9.2",
        "androidx.compose.foundation:foundation:1.9.2",
        "androidx.compose.foundation:foundation-layout:1.9.2",
        "androidx.compose.material:material-icons-core:1.7.0",
        "androidx.compose.material:material-ripple:1.7.0",
        "androidx.compose.runtime:runtime:1.9.2",
        "androidx.compose.runtime:runtime-saveable:1.9.2",
        "androidx.compose.ui:ui:1.9.2",
        "androidx.compose.ui:ui-geometry:1.9.2",
        "androidx.compose.ui:ui-graphics:1.9.2",
        "androidx.compose.ui:ui-text:1.9.2",
        "androidx.compose.ui:ui-tooling-preview:1.9.2",
        "androidx.compose.ui:ui-unit:1.9.2",
        "androidx.compose.ui:ui-util:1.9.2"
    )
}

dependencies {
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui:1.9.2")
    implementation("androidx.compose.ui:ui-graphics:1.9.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.9.2")
    implementation("androidx.compose.foundation:foundation:1.9.2")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
}
