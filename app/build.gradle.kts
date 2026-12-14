import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

// Upload-Schlüssel für das Release-Bundle: aus keystore.properties im Projektordner (steht in .gitignore)
// oder aus Umgebungsvariablen. Ohne beides entsteht ein unsigniertes Bundle. Anleitung: docs/FAHRPLAN.md.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(property: String, env: String): String? = keystoreProperties.getProperty(property) ?: System.getenv(env)
val releaseStoreFile: String? = signingValue("storeFile", "PIP_KEYSTORE_FILE")

android {
    namespace = "de.passtinsportal.app"
    // Compose 1.13 (BOM 2026.12) verlangt compileSdk 37.1. targetSdk bleibt 36 (Play-Pflicht seit 31.08.2026).
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        // Achtung: applicationId ist nach der ersten Play-Veröffentlichung nicht mehr änderbar.
        // Umgekehrte Domain des Anbieters (butterweich.media, dort liegen Website und Datenschutz) plus App-Name. Der Kotlin-Namensraum
        // (namespace, Paket de.passtinsportal) ist davon unabhängig und bleibt bewusst unverändert.
        applicationId = "media.butterweich.sizeguard"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // Release-Signatur nur über keystore.properties (nicht im Repository) oder Umgebungsvariablen.
        create("release") {
            if (releaseStoreFile != null) {
                storeFile = rootProject.file(releaseStoreFile)
                storePassword = signingValue("storePassword", "PIP_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "PIP_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "PIP_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (releaseStoreFile != null) signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        // Optimierte Testversion: wie release (R8, ohne Debugging), aber mit dem lokalen Debug-Schlüssel
        // signiert und daher direkt installierbar. Für Tempo-Tests auf günstigen Geräten und den Nutzertest.
        create("qa") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        // Nur die Sprachen mitliefern, in die die App übersetzt ist (Englisch = Standard in values/).
        // Bibliothekstexte anderer Sprachen bleiben draußen, sonst wäre die App halb übersetzt.
        localeFilters += listOf("en", "de", "es", "fr", "it", "nl", "pl", "pt-rBR", "tr", "in")
    }

    bundle {
        // Alle Sprachen ins Basis-APK statt Sprach-Splits: Die Sprache lässt sich pro App umstellen (Android 13+,
        // locales_config). Mit Splits lädt Play nur die Gerätesprachen, nach dem Umstellen fehlten dann die Texte.
        // Die ganze Ressourcentabelle mit allen Sprachen ist im Bundle gepackt 84 KB groß (gemessen, 1.0.0).
        language { enableSplit = false }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "3g"
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                // Store-Motive und Kontrollbilder bei jedem Testlauf schreiben (app/build/reports/screenshots)
                it.systemProperty("roborazzi.test.record", "true")
                it.systemProperty("export.report.dir", layout.buildDirectory.dir("reports/export").get().asFile.absolutePath)
                it.testLogging { events("passed", "skipped", "failed"); showStandardStreams = true }
            }
        }
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/versions/9/OSGI-INF/MANIFEST.MF")
    }

    lint {
        abortOnError = true
        warningsAsErrors = false
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(testFixtures(project(":core")))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.pdfbox)
}
