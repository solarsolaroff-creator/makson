import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ktlint)
}

// ktlint: style/format checks. `./gradlew ktlintCheck` to verify, `ktlintFormat`
// to auto-fix. Rules are tuned in the repo-root .editorconfig.
ktlint {
    version.set(libs.versions.ktlintTool.get())
    // Generated sources (e.g. Compose resources' Res.kt) are excluded via the
    // repo-root .editorconfig (`[**/build/**] ktlint = disabled`).
}

kotlin {
    // ----- Android target (produces the APK) -----
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    // ----- Desktop target (JVM) — reuses everything in commonMain -----
    jvm("desktop")

    sourceSets {
        val desktopMain by getting

        // Both targets run on the JVM, so plain-JVM helpers (the file-backed blob
        // storage behind AppStorage) are kept in one file and compiled into each,
        // rather than copied into androidMain and desktopMain by hand.
        val jvmSharedDir = "src/jvmShared/kotlin"
        androidMain.get().kotlin.srcDir(jvmSharedDir)
        desktopMain.kotlin.srcDir(jvmSharedDir)

        // commonMain = the code shared by Android AND desktop:
        // the Max protocol client, data models, repository, ViewModel and Compose UI.
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)

            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.websockets)

            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }

        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp) // Ktor engine for Android
            implementation(libs.androidx.media3.exoplayer) // in-app video playback
            implementation(libs.androidx.media3.ui)
            // Some videos are only offered as HLS; without this module ExoPlayer's default
            // factory can't load HLS and throws ClassNotFoundException on play.
            implementation(libs.androidx.media3.exoplayer.hls)
            // QR scanning (web-login authorize)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.mlkit.barcode.scanning)
            // WebRTC media stack for voice/video calls (standard Google WebRTC,
            // BSD-licensed — NOT VK's binaries). Native .so per ABI.
            implementation(libs.stream.webrtc.android)
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.cio) // Ktor engine for desktop JVM
        }
    }
}

android {
    namespace = "ru.solarsolaroff.maxik"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "ru.solarsolaroff.maxik"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        // Version is overridable from CI (tag-driven release): MAXIK_VERSION_NAME
        // comes from the git tag, MAXIK_VERSION_CODE from the CI run number.
        versionCode = System.getenv("MAXIK_VERSION_CODE")?.toIntOrNull() ?: 1
        versionName = System.getenv("MAXIK_VERSION_NAME") ?: "1.0.0"
        // Launcher label; the debug build overrides it to distinguish the dev copy.
        manifestPlaceholders["appLabel"] = "@string/app_name"
    }

    // Signing: env vars win (CI); otherwise keystore.properties in the repo root
    // (git-ignored) points at the release keystore. Without either, the release APK
    // is left unsigned and the debug APK is auto-signed with the debug key.
    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps =
        Properties().apply {
            if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
        }
    val envStoreFile = System.getenv("MAXIK_KEYSTORE")?.takeIf { it.isNotBlank() }
    val propStoreFile =
        keystoreProps.getProperty("storeFile")
            ?.takeIf { it.isNotBlank() }
            ?.let { rootProject.file(it) }
            ?.takeIf { it.exists() }
            ?.absolutePath
    val storeFilePath = envStoreFile ?: propStoreFile
    val releaseSigning =
        if (storeFilePath != null) {
            signingConfigs.create("release") {
                storeFile = file(storeFilePath)
                storePassword = System.getenv("MAXIK_KEYSTORE_PASSWORD") ?: keystoreProps.getProperty("storePassword")
                keyAlias = System.getenv("MAXIK_KEY_ALIAS") ?: keystoreProps.getProperty("keyAlias")
                keyPassword = System.getenv("MAXIK_KEY_PASSWORD") ?: keystoreProps.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        } else {
            null
        }

    buildTypes {
        getByName("debug") {
            // Distinct package id so the dev build installs ALONGSIDE the release
            // (ru.solarsolaroff.maxik) instead of conflicting with it. Gives a separate
            // data directory and avoids a signature-mismatch install failure. Label
            // override (see AndroidManifest) tells them apart.
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            manifestPlaceholders["appLabel"] = "Maxik Dev"
        }
        getByName("release") {
            // R8 code shrinking + obfuscation. Library consumer rules (Ktor, Coil,
            // kotlinx-serialization, coroutines) are applied automatically; our extra
            // keeps live in proguard-rules.pro.
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (releaseSigning != null) {
                signingConfig = releaseSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Generate the resource accessors (Res.drawable.*) under a stable, explicit
// package so UI code imports `ru.solarsolaroff.maxik.resources.Res` predictably.
compose.resources {
    publicResClass = true
    packageOfResClass = "ru.solarsolaroff.maxik.resources"
}

compose.desktop {
    application {
        mainClass = "ru.solarsolaroff.maxik.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Maxik"
            packageVersion = "1.0.0"
        }
    }
}
