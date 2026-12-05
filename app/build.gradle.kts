plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "br.com.jwasssistirtv"
    compileSdk = 35
    defaultConfig {
        applicationId = "br.com.jwasssistirtv"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
