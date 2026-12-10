import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}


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

    }

    // Tres ambientes para la API.
    flavorDimensions += "environment"

    productFlavors {
        create("local") {
            dimension = "environment"

            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"http://10.181.141.84:8000/api/\""
            )


            buildConfigField(
                "String",
                "TITILER_BASE_URL",
                "\"http://10.181.141.84:8001/\""
            )

            applicationIdSuffix = ".local"
        }

        create("development") {
            dimension = "environment"

            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"https://proyectos-didt.inictel-uni.edu.pe/api/palta/\""
            )

            buildConfigField(
                "String",
                "TITILER_BASE_URL",
                "\"https://proyectos-didt.inictel-uni.edu.pe/api/tiles/\""
            )

            applicationIdSuffix = ".dev"
        }

        create("production") {
            dimension = "environment"

            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"https://proyectos-didt.inictel-uni.edu.pe/api/palta/\""
            )

            buildConfigField(
                "String",
                "TITILER_BASE_URL",
                "\"https://TU-DOMINIO-TITILER.ngrok-free.dev/\""
            )
        }
    }

    buildTypes {
        debug {
        }
        release {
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
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.navigation.navigation.compose)
    implementation(libs.io.coil.compose)
    implementation(libs.litert)
    implementation(libs.retrofit2.retrofit)
    implementation(libs.retrofit2.gson)
    implementation(libs.maplibre.android)
    implementation(libs.vico.compose)
    implementation(libs.bcrypt)
    implementation(libs.androidx.exifinterface)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    // org.json real para tests JVM (en android.jar es un stub sin implementación)
    testImplementation("org.json:json:20240303")
}
