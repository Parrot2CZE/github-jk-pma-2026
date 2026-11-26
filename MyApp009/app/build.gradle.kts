plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)   // KSP – generuje kód pro Room
}

android {
    namespace = "com.example.myapp009"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapp009"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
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
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Room – databáze (runtime + Kotlin rozšíření pro Flow/korutiny + KSP kompilátor)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // lifecycleScope (korutiny navázané na životní cyklus aktivity)
    implementation(libs.androidx.lifecycle.runtime.ktx)
}
