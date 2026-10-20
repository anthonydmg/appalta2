import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ---------------------------------------------------------------------
// Variables de entorno de la app: env.properties (local, fuera de git).
// Plantilla documentada: env.properties.example. Prioridad: variable del
// sistema (CI) > env.properties > valor por defecto.
// ---------------------------------------------------------------------
val envProperties = Properties().apply {
    rootProject.file("env.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun envValue(name: String, default: String): String =
    (System.getenv(name) ?: envProperties.getProperty(name) ?: default).trim()

// URL base del API con "/" final (Retrofit la exige) y HTTPS fuera de debug
fun apiBaseUrl(name: String, default: String, requireHttps: Boolean): String {
    val url = envValue(name, default)
    require(url.endsWith("/")) { "$name debe terminar en \"/\" (m): $url" }
    require(!requireHttps || url.startsWith("https://")) { "$name debe usar https:// en release: $url" }
    return "\"$url\""
}

android {
    namespace = "pe.inicteluni.appalta2"
    compileSdk = 36

    defaultConfig {
        applicationId = "pe.inicteluni.appalta2"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Backend local. Emulador: 10.0.2.2 es el "localhost" de la PC; teléfono físico: IP de la PC
            buildConfigField("String", "API_BASE_URL",
                apiBaseUrl("API_BASE_URL_DEBUG", "http://10.0.2.2:8000/api/", requireHttps = false))
        }
        release {
            buildConfigField("String", "API_BASE_URL",
                apiBaseUrl("API_BASE_URL_RELEASE", "https://proyectos-didt.inictel-uni.edu.pe/api/palta/", requireHttps = true))
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }


    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources {
        noCompress += listOf("tflite", "lite")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.viewmodel)
    implementation(libs.kotlinx.kotlinx.coroutines.core)
    implementation(libs.kotlinx.kotlinx.coroutines.android)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.material2)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.window.size)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.navigation.navigation.compose)
    implementation(libs.io.coil.compose)
    implementation(libs.litert)
    implementation(libs.retrofit2.retrofit)
    implementation(libs.retrofit2.gson)
    implementation(libs.maplibre.android)
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)
    implementation(libs.bcrypt)
    testImplementation(libs.junit)
    // org.json real para tests JVM (en android.jar es un stub sin implementación)
    testImplementation("org.json:json:20240303")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}