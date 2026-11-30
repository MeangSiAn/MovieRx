import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val versionMajor = 1   // 정규
val versionHotfix = 0  // 핫픽스
val versionQa = 1      // QA

//////
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if(file.exists()) file.inputStream().use { load(it) }
}
//////

android {
    namespace = "com.mosstis.movierx"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.mosstis.movierx"
        minSdk = 24
        targetSdk = 36
        versionCode = versionMajor * 10_000 + versionHotfix * 100 + versionQa
        versionName = "$versionMajor.$versionHotfix.$versionQa"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storePath = localProperties.getProperty("RELEASE_STORE_FILE")
            // 키가 없는 환경(다른 PC 등)에서도 debug 빌드는 되도록, 값이 있을 때만 설정
            if (storePath != null) {
                storeFile = file(storePath)
                storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD")
                keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS")
                keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true   // 안 쓰는 리소스까지 제거
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

hilt {
    enableAggregatingTask = true
}

dependencies {
    implementation(project(":feature:splash"))
    implementation(project(":feature:ottselect"))
    implementation(project(":feature:receipt"))
    implementation(project(":feature:detail"))
    implementation(project(":feature:bookmark"))
    implementation(project(":feature:setting"))
    implementation(project(":feature:explore"))
    implementation(project(":feature:search"))

    implementation(project(":data:system"))
    implementation(project(":data:provider"))
    implementation(project(":data:movie"))

    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // MainActivity(단일 진입점)가 :app에 있으므로 setContent/Theme 적용에 필요한 최소 Compose 의존성만 유지
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
