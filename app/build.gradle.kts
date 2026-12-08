plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.longdz.fftool"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.longdz.fftool"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0 BETA"
    }
}
