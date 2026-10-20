import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ---------------------------------------------------------------------
// Variables de entorno (mismo esquema que el backend), en la raíz del proyecto:
//   .env             build debug   (fuera de git)
//   .env.production  build release (fuera de git)
//   .env.example     plantilla única (en git)
// Prioridad: variable del sistema (CI) > archivo > valor por defecto.
// ---------------------------------------------------------------------
fun loadEnvFile(name: String) = Properties().apply {
    rootProject.file(name).takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

val debugEnv = loadEnvFile(".env")
val releaseEnv = loadEnvFile(".env.production")

fun Properties.value(name: String): String? =
    (System.getenv(name) ?: getProperty(name))?.trim()?.takeIf { it.isNotEmpty() && "REEMPLAZAR" !in it }

// URL base del API con "/" final (Retrofit la exige); en release solo HTTPS
fun apiBaseUrl(env: Properties, file: String, default: String, requireHttps: Boolean): String {
    val url = env.value("API_BASE_URL") ?: default
    require(url.endsWith("/")) { "API_BASE_URL debe terminar en \"/\" ($file): $url" }
    require(!requireHttps || url.startsWith("https://")) { "API_BASE_URL debe usar https:// ($file): $url" }
    return "\"$url\""
}

// Firma del release (Play Store). Sin estas variables el APK/AAB release sale sin firmar.
val releaseKeystore = releaseEnv.value("RELEASE_KEYSTORE_FILE")?.let { rootProject.file(it) }

android {
    namespace = "pe.inicteluni.appalta2"
    compileSdk = 36

    defaultConfig {
        applicationId = "pe.inicteluni.appalta2"
        minSdk = 24
        targetSdk = 35
        // Subir versionCode en cada publicación en Play Store
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystore != null) {
            require(releaseKeystore.exists()) { "RELEASE_KEYSTORE_FILE no existe (.env.production): $releaseKeystore" }
            create("release") {
                storeFile = releaseKeystore
                storePassword = releaseEnv.value("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = releaseEnv.value("RELEASE_KEY_ALIAS")
                keyPassword = releaseEnv.value("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Backend local. Emulador: 10.0.2.2 es el "localhost" de la PC; teléfono físico: IP de la PC
            buildConfigField("String", "API_BASE_URL",
                apiBaseUrl(debugEnv, ".env", "http://10.0.2.2:8000/api/", requireHttps = false))
        }
        release {
            buildConfigField("String", "API_BASE_URL",
                apiBaseUrl(releaseEnv, ".env.production", "https://proyectos-didt.inictel-uni.edu.pe/api/palta/", requireHttps = true))
            signingConfigs.findByName("release")?.let { signingConfig = it }
            // R8 desactivado hasta probar en dispositivo las reglas de Gson/Retrofit/LiteRT (proguard-rules.pro)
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
