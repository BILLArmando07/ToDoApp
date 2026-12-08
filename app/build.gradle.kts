// ARCHIVO DE CONFIGURACIÓN DE GRADLE PARA EL MÓDULO :app
// Declara los plugins, SDKs objetivo, configuraciones de compilación y librerías del proyecto.

plugins {
    alias(libs.plugins.android.application) // Plugin oficial de Android Application
    alias(libs.plugins.ksp) // Kotlin Symbol Processing (requerido por Room para generar código SQL en tiempo de compilación)
}

android {
    namespace = "com.example.todoapp"
    compileSdk = 37 // SDK de compilación para usar las API más recientes de Android

    defaultConfig {
        applicationId = "com.example.todoapp"
        minSdk = 24 // Android 7.0 Nougat (soporta el 99%+ de dispositivos Android activos)
        targetSdk = 35 // SDK objetivo de ejecución
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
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
        viewBinding = true
    }
}

dependencies {
    // Componentes base de Android Jetpack y Material Design
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.constraintlayout)

    // DataStore Preferences: Almacenamiento asíncrono de sesión de usuario y preferencias de tema e idioma
    implementation(libs.androidx.datastore.preferences)

    // Room DB: Persistencia de datos local en base de datos SQLite
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Autenticación Biométrica: Sensor de Huella Digital para tareas con prioridad Crítica
    implementation(libs.androidx.biometric)

    // Cliente HTTP Retrofit + Converter Gson + Interceptor de logs OkHttp + Corrutinas
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.coroutines.android)

    // Pruebas unitarias y de UI
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
