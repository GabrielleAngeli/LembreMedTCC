plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    id("com.google.gms.google-services")
}


android {
    namespace = "br.ifsp.lembremed"
    compileSdk = 35

    defaultConfig {
        applicationId = "br.ifsp.lembremed"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
    // Adiciona configuração para substituir a instalação existente
    adbOptions {
        installOptions("-r", "-d")
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }


}
dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")
    implementation(project(":core"))
    implementation(project(":features:home"))
    implementation(project(":features:login"))
    implementation(project(":features:medicationFrequency"))
    implementation(project(":features:welcome"))
    implementation(project(":features:assistedRegistration"))
    implementation(project(":features:assistedDetails"))
    implementation(project(":features:medicationSearch"))
    implementation(project(":features:medicationCompartment"))
    implementation(project(":features:medicationFrequency"))
    implementation(project(":features:medicationStockReminder"))
    implementation(project(":features:medicationDetails"))
    implementation(project(":features:settings"))
    implementation(project(":features:assistedhome"))
    implementation(project(":features:progress"))
    implementation(project(":features:assistedProgressDetails"))
    implementation(project(":features:assistedTreatment"))
    implementation(project(":features:dispenserConfig"))
    implementation(project(":features:profile"))

    // LiveData integration with Compose
    implementation("androidx.compose.runtime:runtime-livedata:1.5.4")
    // Firebase Cloud Messaging
    implementation(platform("com.google.firebase:firebase-bom:32.6.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // Core do Koin
    val koin_android_version = "3.5.0"
    implementation("io.insert-koin:koin-android:$koin_android_version")
    implementation("io.insert-koin:koin-androidx-compose:$koin_android_version")

    implementation("androidx.navigation:navigation-compose:2.7.7")


    implementation(libs.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation (platform(libs.firebase.bom))
    implementation (libs.google.firebase.firestore.ktx)

    implementation(libs.google.services)

    // ThreeTenABP para compatibilidade com API de data/hora
    implementation("com.jakewharton.threetenabp:threetenabp:1.4.6")
}
