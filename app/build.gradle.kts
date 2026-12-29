plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.tejaratnama.app"
    compileSdk = 34

    // Read release signing values from Gradle properties or environment variables.
    // Secret values are never stored in the repository.
    val releaseStoreFile = listOf("RELEASE_STORE_FILE", "STORE_FILE", "storeFile", "release.storeFile")
        .firstNotNullOfOrNull { k -> System.getenv(k) ?: (project.findProperty(k) as? String) }
    val releaseStorePassword = listOf("RELEASE_STORE_PASSWORD", "STORE_PASSWORD", "storePassword", "release.storePassword", "RELEASE_KEYSTORE_PASSWORD")
        .firstNotNullOfOrNull { k -> System.getenv(k) ?: (project.findProperty(k) as? String) }
    val releaseKeyAlias = listOf("RELEASE_KEY_ALIAS", "KEY_ALIAS", "keyAlias", "release.keyAlias")
        .firstNotNullOfOrNull { k -> System.getenv(k) ?: (project.findProperty(k) as? String) }
    val releaseKeyPassword = listOf("RELEASE_KEY_PASSWORD", "KEY_PASSWORD", "keyPassword", "release.keyPassword")
        .firstNotNullOfOrNull { k -> System.getenv(k) ?: (project.findProperty(k) as? String) }
    val releaseSigningReady = releaseStoreFile != null && releaseStorePassword != null &&
        releaseKeyAlias != null && releaseKeyPassword != null

    defaultConfig {
        applicationId = "com.tejaratnama.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 3
        versionName = "1.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseSigningReady) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword!!
                keyAlias = releaseKeyAlias!!
                keyPassword = releaseKeyPassword!!
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseSigningReady) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                signingConfig = signingConfigs.getByName("debug")
                logger.warn("WARNING: Release signing credentials are not set. Using the debug key. This build is TEST-ONLY and is NOT ready for official release.")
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
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.security:security-crypto:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
