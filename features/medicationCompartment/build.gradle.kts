plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
}

android {
    namespace = "br.ifsp.lembremed.medicationcompartment"
    compileSdk = 34

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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

    kotlin {
        sourceSets.all {
            kotlin.srcDir("build/generated/ksp/main/kotlin")
        }
    }
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    implementation(project(":core"))

    implementation (libs.androidx.core.ktx)
    implementation (libs.androidx.appcompat)
    implementation(libs.material)
    implementation (libs.androidx.runtime.android)
    implementation (libs.androidx.material3.android)
    implementation (libs.androidx.ui.tooling.preview.android)
    implementation (libs.androidx.ui.tooling)
    implementation (libs.firebase.firestore.ktx)
    implementation( libs.hilt.android)
    implementation(libs.firebase.crashlytics.buildtools)
    implementation(libs.androidx.room.common.jvm)
    testImplementation (libs.junit)
    androidTestImplementation (libs.androidx.junit)
    androidTestImplementation( libs.androidx.espresso.core)
    implementation (libs.androidx.foundation.layout.android)
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.gms:google-services:4.4.2")
    implementation ("com.google.code.gson:gson:2.10.1")

    implementation ("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    // Core do Koin

    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.lifecycle.viewmodel.ktx)

    implementation(libs.gson)


    implementation (platform(libs.firebase.bom))
    implementation (libs.google.firebase.firestore.ktx)

}