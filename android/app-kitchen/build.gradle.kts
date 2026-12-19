import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

fun requireKeystoreProp(name: String): String =
    keystoreProps.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: throw org.gradle.api.GradleException(
            "Missing or blank '$name' in android/keystore.properties."
        )

android {
    namespace = "com.rubinakitchen.kitchen"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rubinakitchen.kitchen"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "1.2.2"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file(requireKeystoreProp("storeFile"))
                storePassword = requireKeystoreProp("storePassword")
                keyAlias = requireKeystoreProp("keyAlias")
                keyPassword = requireKeystoreProp("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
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
}

dependencies {
    implementation(project(":core:design"))
    implementation(project(":core:network"))
    implementation(project(":core:update"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.play.services.location)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}

if (!keystorePropsFile.exists()) {
    tasks.matching {
        it.name.startsWith("assembleRelease") ||
            it.name.startsWith("bundleRelease") ||
            it.name == "validateSigningRelease" ||
            it.name == "preReleaseBuild"
    }.configureEach {
        doFirst {
            throw org.gradle.api.GradleException(
                "Missing android/keystore.properties for release signing. See README.md to generate android/keystore/rubina-release.jks."
            )
        }
    }
}
