plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.mosstis.movierx.data.system"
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

hilt {
    enableAggregatingTask = true
}

dependencies {
    implementation(project(":domain:system"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(project(":core:network"))
    implementation(libs.kotlinx.coroutines.core)
}
