import java.util.Properties

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if(file.exists()) file.inputStream().use { load(it) }
}

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.mosstis.movierx.core.network"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24

        buildConfigField(
            "String",
            "APP_TOKEN",
            "\"${localProperties.getProperty("X-API-Key", "")}\"",
        )

        // 서버 주소는 저장소에 올리지 않도록 local.properties의 BASE_URL에서 읽는다.
        // Retrofit baseUrl은 반드시 '/'로 끝나야 한다.
        val baseUrl = localProperties.getProperty("BASE_URL")
            ?: error("local.properties에 BASE_URL=https://.../ 를 추가하세요.")
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }

}

hilt {
    enableAggregatingTask = true
}

dependencies {
    // safeApiCall이 던지는 AppException/AppError를 data 모듈에서도 쓰므로 api로 노출
    api(project(":core:common"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // data 모듈이 MovieApi/DTO를 쓰고 HttpException 등을 처리하므로 Retrofit은 api로 노출
    api(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
}
