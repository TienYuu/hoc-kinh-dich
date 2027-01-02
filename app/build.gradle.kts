import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

// Khóa ký nằm ngoài repo. Không có file này thì bản release dùng khóa debug.
val khoa = Properties().apply {
    val f = rootProject.file("khoa-ky.properties")
    if (f.exists()) f.inputStream().use(::load)
}

android {
    namespace = "vn.hockinhdich"
    compileSdk = 36
    defaultConfig {
        applicationId = "vn.hockinhdich"
        minSdk = 26
        targetSdk = 36
        versionCode = 11
        versionName = "0.9.1"
    }
    signingConfigs {
        if (khoa.isNotEmpty()) create("rieng") {
            storeFile = file(khoa.getProperty("file"))
            storePassword = khoa.getProperty("matKhau")
            keyAlias = khoa.getProperty("ten")
            keyPassword = khoa.getProperty("matKhau")
        }
    }
    buildTypes {
        release {
            // Không rút gọn mã, để bản gửi đi giống hệt bản đã kiểm thử.
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("rieng") ?: signingConfigs.getByName("debug")
        }
    }
    buildFeatures { compose = true }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all { t -> System.getProperty("robolectric.dependency.repo.url")?.let { t.systemProperty("robolectric.dependency.repo.url", it) } }
    }
}

kotlin { jvmToolchain(21) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation(platform("androidx.compose:compose-bom:2025.10.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
