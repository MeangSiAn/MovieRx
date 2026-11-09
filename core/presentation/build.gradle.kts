plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mosstis.movierx.core.presentation"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // BaseViewModel.launchCatching의 onError가 AppError를 노출하므로 api로 노출
    api(project(":core:common"))

    api(libs.androidx.lifecycle.viewmodel)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
}
