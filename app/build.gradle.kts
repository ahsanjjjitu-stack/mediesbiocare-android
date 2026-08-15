plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.jitu.medicsbiocare"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.jitu.medicsbiocare"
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.cardview)
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.play.services.cast.tv)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    //noinspection GradleDependency,UseTomlInstead
    implementation(platform("com.google.firebase:firebase-bom:34.13.0"))
    
    //noinspection GradleDependency,UseTomlInstead
    implementation ("com.google.android.material:material:1.12.0")


    //noinspection GradleDependency,UseTomlInstead
    implementation("androidx.lifecycle:lifecycle-livedata:2.6.1")

    //noinspection GradleDependency,UseTomlInstead
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.6.1")

    //noinspection UseTomlInstead
    implementation ("de.hdodenhof:circleimageview:3.1.0")
    // image load glide.
    //noinspection UseTomlInstead,NewerVersionAvailable
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    //noinspection UseTomlInstead,NewerVersionAvailable
    annotationProcessor ("com.github.bumptech.glide:compiler:4.16.0")

    //noinspection GradleDependency,UseTomlInstead,NewerVersionAvailable
    implementation("com.google.android.material:material:1.12.0")
    //noinspection UseTomlInstead,GradleDependency
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")
    //noinspection UseTomlInstead
    implementation("com.cloudinary:cloudinary-android:3.1.2")
}