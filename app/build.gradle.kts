plugins {
    id("com.android.application")
}

android {
    namespace = "com.mylejia.launcher"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.mylejia.launcher"
        minSdk = 21
        targetSdk = 28
        versionCode = 2
        versionName = "bridge-1.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // 项目未依赖 AndroidX，仅使用框架 API。
    lint {
        abortOnError = false
        checkReleaseBuilds = false
        // targetSdk 28 针对 Android 9 TV 盒子，不上架 Google Play，无需满足其 33+ 要求。
        disable += "ExpiredTargetSdkVersion"
    }
}
