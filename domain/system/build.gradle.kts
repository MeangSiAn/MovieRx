import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// domain은 순수 Kotlin(JVM) 모듈 — Android 플러그인을 적용하지 않아 프레임워크 의존을 Gradle 단계에서 차단한다.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:common"))

    // UseCase 생성자 주입(@Inject)용 — Hilt/Android 없이 표준 어노테이션만 사용
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}
