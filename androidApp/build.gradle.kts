import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun propiedad(nombre: String): String =
    (local.getProperty(nombre) ?: providers.gradleProperty(nombre).orNull ?: System.getenv(nombre) ?: "").trim()

// Por defecto siempre producción (app interna para clientes). Solo para desarrollo local:
// en local.properties → circuito.apiDev=http://10.0.2.2:8081
val apiProd = "https://portal.monitor.com.py"
val apiDev = propiedad("circuito.apiDev").ifBlank { apiProd }

val versionApp = Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }
val versionCodigo = versionApp.getProperty("versionCode").trim().toInt()
val versionNombre = versionApp.getProperty("versionName").trim()

android {
    namespace = "py.com.monitor.circuito"
    compileSdk = 35

    defaultConfig {
        applicationId = "py.com.monitor.circuito"
        minSdk = 26
        targetSdk = 35
        versionCode = versionCodigo
        versionName = versionNombre
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            buildConfigField("String", "API_BASE_URL", "\"$apiDev\"")
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"$apiProd\"")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.security.crypto)
}
