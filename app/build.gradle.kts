plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.samsara.udaya"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.samsara.udaya"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.0-beta.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storeFileProp = (project.findProperty("samsaraStoreFile") as String?)
                ?: System.getenv("SAMSARA_STORE_FILE")
            val storePasswordProp = (project.findProperty("samsaraStorePassword") as String?)
                ?: System.getenv("SAMSARA_STORE_PASSWORD")
                ?: ""
            val keyAliasProp = (project.findProperty("samsaraKeyAlias") as String?)
                ?: System.getenv("SAMSARA_KEY_ALIAS")
                ?: ""
            val keyPasswordProp = (project.findProperty("samsaraKeyPassword") as String?)
                ?: System.getenv("SAMSARA_KEY_PASSWORD")
                ?: storePasswordProp

            if (!storeFileProp.isNullOrBlank() && file(storeFileProp).exists() &&
                storePasswordProp.isNotEmpty() && keyAliasProp.isNotEmpty()
            ) {
                storeFile = file(storeFileProp)
                storePassword = storePasswordProp
                keyAlias = keyAliasProp
                keyPassword = keyPasswordProp
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSigning = signingConfigs.findByName("release")
            if (releaseSigning?.storeFile?.exists() == true && !releaseSigning.storePassword.isNullOrEmpty()) {
                signingConfig = releaseSigning
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        aidl = false
        buildConfig = false
        shaders = false
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

afterEvaluate {
    val projDir = projectDir
    val vName = android.defaultConfig.versionName ?: "1.0"
    
    tasks.named("assembleRelease").configure {
        doLast {
            val apkDir = File(projDir, "build/outputs/apk/release")
            val oldFile = File(apkDir, "app-release.apk")
            if (oldFile.exists()) {
                val newFile = File(apkDir, "Udaya - $vName.apk")
                if (newFile.exists()) newFile.delete()
                oldFile.renameTo(newFile)
                println("Renamed APK to: ${newFile.name}")
            }
        }
    }
    tasks.named("assembleDebug").configure {
        doLast {
            val apkDir = File(projDir, "build/outputs/apk/debug")
            val oldFile = File(apkDir, "app-debug.apk")
            if (oldFile.exists()) {
                val newFile = File(apkDir, "Udaya - $vName (Debug).apk")
                if (newFile.exists()) newFile.delete()
                oldFile.renameTo(newFile)
                println("Renamed Debug APK to: ${newFile.name}")
            }
        }
    }
}

kotlin {
    jvmToolchain(17)
}

ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
