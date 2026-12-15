import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
}

// ---------------------------------------------------------------------------
// Signing
// ---------------------------------------------------------------------------
// Debug AND release builds are signed with the same key, so an APK built here can
// be installed over one built on another machine without uninstalling the app.
// Without this, Android rejects the update with
//   INSTALL_FAILED_UPDATE_INCOMPATIBLE: signatures do not match
// because every machine generates its own ~/.android/debug.keystore.
//
// Key location: signing.properties (git-ignored), or env vars for CI.
// If no key is configured the build silently falls back to the default debug key.
val baenhiSigningProps: Properties = Properties()
rootProject.file("signing.properties").takeIf { it.exists() }?.inputStream()?.use { baenhiSigningProps.load(it) }

val baenhiStoreFile: File? =
    (baenhiSigningProps.getProperty("storeFile") ?: System.getenv("BAENHI_STORE_FILE"))
        ?.let { rootProject.file(it) }
        ?.takeIf { it.exists() }

android {
  namespace = "com.example.baenhi"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.example.baenhi"
    minSdk = 24
    targetSdk = 36
    versionCode = 17
    versionName = "2.5.8"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // Ship only the languages the app actually has strings for.
    resourceConfigurations += listOf("en", "bn")
  }

  signingConfigs {
    if (baenhiStoreFile != null) {
      create("baenhi") {
        storeFile = baenhiStoreFile
        storePassword = baenhiSigningProps.getProperty("storePassword") ?: System.getenv("BAENHI_STORE_PASSWORD")
        keyAlias = baenhiSigningProps.getProperty("keyAlias") ?: System.getenv("BAENHI_KEY_ALIAS") ?: "baenhi"
        keyPassword = baenhiSigningProps.getProperty("keyPassword") ?: System.getenv("BAENHI_KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    debug {
      // Re-installing over a previous Baenhi build must never fail with a signature clash.
      if (baenhiStoreFile != null) signingConfig = signingConfigs.getByName("baenhi")
    }
    release {
      // 1x PNGs only: the app ships vector icons, so the four extra raster
      // densities only add size. Crunch shrinks the few remaining PNGs.
      isCrunchPngs = true
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (baenhiStoreFile != null) signingConfig = signingConfigs.getByName("baenhi")
    }
  }
  compileOptions {
    isCoreLibraryDesugaringEnabled = true
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// A release APK without the signing key is unsigned and Android rejects it
// with "package appears to be invalid" — that shipped once (v2.5.2) because
// signing.properties/baenhi-release.jks were missing from the project folder
// and the build silently fell back to no signature. Fail loudly instead.
gradle.taskGraph.whenReady {
    val releasePackaging = allTasks.any {
        it.name in setOf("assembleRelease", "bundleRelease", "packageRelease")
    }
    if (releasePackaging && baenhiStoreFile == null) {
        throw GradleException(
            "Release signing key missing: put signing.properties + baenhi-release.jks " +
                "in the project root (or run ./scripts/setup-signing.sh) before building a release. " +
                "An unsigned release APK cannot be installed."
        )
    }
}

dependencies {
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.animation)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)

  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}
