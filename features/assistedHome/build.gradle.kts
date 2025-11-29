plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    id("kotlin-kapt")

}

android {
    namespace = "br.ifsp.lembremed.assistedHome"
    compileSdk = 34
    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
        multiDexEnabled = true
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
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

}
dependencies {
    implementation(project(":core"))
    implementation(project(":features:progress"))
    implementation(project(":features:assistedTreatment"))

    implementation (libs.androidx.core.ktx)
    implementation (libs.androidx.appcompat)
    implementation(libs.material)
    implementation (libs.androidx.runtime.android)
    implementation (libs.androidx.material3.android)
    implementation (libs.androidx.ui.tooling.preview.android)
    implementation (libs.firebase.firestore.ktx)
    implementation( libs.hilt.android)
    implementation("androidx.activity:activity-compose:1.8.1")

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)

    // Date/Time compatibility
    api("org.threeten:threetenbp:1.6.8:no-tzdb")
    implementation("com.jakewharton.threetenabp:threetenabp:1.4.6")

    testImplementation (libs.junit)
    androidTestImplementation (libs.androidx.junit)
    androidTestImplementation( libs.androidx.espresso.core)
    implementation (libs.androidx.foundation.layout.android)
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.gms:google-services:4.4.2")

    implementation ("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    // Core do Koin
    val koin_android_version = "3.5.0"
    implementation("io.insert-koin:koin-android:$koin_android_version")
    implementation("io.insert-koin:koin-androidx-compose:$koin_android_version")


    implementation (platform(libs.firebase.bom))
    implementation (libs.google.firebase.firestore.ktx)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")
}