import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

val googleWebClientId = (project.findProperty("GOOGLE_WEB_CLIENT_ID") as? String)?.trim().orEmpty()
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.rubinakitchen.customer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rubinakitchen.customer"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "1.2.2"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                val storeFilePath = keystoreProps.getProperty("storeFile")?.trim().orEmpty()
                val storePwd = keystoreProps.getProperty("storePassword")?.trim().orEmpty()
                val alias = keystoreProps.getProperty("keyAlias")?.trim().orEmpty()
                val keyPwd = keystoreProps.getProperty("keyPassword")?.trim().orEmpty()
                if (storeFilePath.isBlank() || storePwd.isBlank() || alias.isBlank() || keyPwd.isBlank()) {
                    throw GradleException(
                        "Incomplete android/keystore.properties. Required keys: storeFile, storePassword, keyAlias, keyPassword.",
                    )
                }
                storeFile = rootProject.file(storeFilePath)
                storePassword = storePwd
                keyAlias = alias
                keyPassword = keyPwd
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
        buildConfig = true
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
    implementation(libs.androidx.navigation.compose)

    implementation(libs.osmdroid.android)
    implementation(libs.play.services.location)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.auth)

    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
}

if (!keystorePropsFile.exists()) {
    tasks.matching {
        it.name.startsWith("assembleRelease") ||
            it.name.startsWith("bundleRelease") ||
            it.name == "validateSigningRelease" ||
            it.name == "preReleaseBuild"
    }.configureEach {
        doFirst {
            throw GradleException(
                "Missing android/keystore.properties for release signing. See README.md to generate android/keystore/rubina-release.jks.",
            )
        }
    }
}
