plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services) // activa el plugin que lee google-services.json
}

android {
    namespace = "com.example.diariodelectura"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.diariodelectura"
        minSdk = 24
        targetSdk = 36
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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(platform(libs.firebase.bom)) // BoM: fija las versiones compatibles de Firebase
    implementation(libs.firebase.auth) // Firebase Authentication (correo y contraseña)
    // Firestore: base de datos en la nube (la version la fija la BoM de arriba)
    implementation(libs.firebase.firestore)
    // Firebase AI Logic: permite llamar a Gemini desde la app (la version tambien la fija la BoM)
    implementation(libs.firebase.ai)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}