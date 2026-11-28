plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.xp.demo"
    compileSdk = 36
    defaultConfig {
        applicationId = "dev.xp.demo"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
        buildConfigField("String", "XP_URL", "\"${providers.gradleProperty("xpUrl").getOrElse("http://10.0.2.2:4400")}\"")
    }
    buildTypes {
        // Untuk benchmark: Compose di build debug jauh lebih lambat. Ditandatangani dengan kunci debug.
        release { signingConfig = signingConfigs.getByName("debug") }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets["main"].java.srcDirs("src/main/kotlin")
}

// Target Java 17 dengan JDK yang dipakai Gradle (JDK bawaan Android Studio sudah cukup),
// tanpa mewajibkan JDK 17 terpasang.
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":xp-android"))
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
}

// Komponen dikompilasi ke dalam APK (seperti build release untuk Play Store):
//   ./gradlew :demo:installDebug -PxpNative
// Butuh `npx xp serve` jalan di komputer ini (default http://localhost:4400, ganti dengan -PxpRemote=...).
if (providers.gradleProperty("xpNative").isPresent) {
    extra["xpRemote"] = providers.gradleProperty("xpRemote").getOrElse("http://localhost:4400")
    apply(from = "../xp-components.gradle")
}
