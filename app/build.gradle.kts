import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions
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
// Key location, in order:
//   1. ~/.config/baenhi/signing.properties  <-- fill ONCE, survives every
//      project zip/re-clone, so the signature never needs copy-pasting again
//   2. signing.properties in the project root (git-ignored, legacy)
//   3. env vars for CI
// A relative storeFile is resolved against the folder of the properties
// file it came from. If no key is configured the build falls back to the
// default debug key (release packaging fails loudly below).
//
// PERMANENT AUTO-MIGRATION: if the permanent location
// (~/.config/baenhi/) has no signing.properties yet but the project folder
// does (legacy copy the user kept re-pasting after every zip), Gradle
// copies signing.properties + the keystore there automatically on
// configure — no manual step, no script to run. From then on every
// future zip/clone finds the key in the permanent location.
fun baenhiRestrictPerms(file: File, perms: String) {
    // Best effort only (POSIX filesystems); never fail the build over this.
    runCatching {
        Files.setPosixFilePermissions(file.toPath(), PosixFilePermissions.fromString(perms))
    }
}
val baenhiPermanentDir = File(System.getProperty("user.home"), ".config/baenhi")
val baenhiPermanentProps = File(baenhiPermanentDir, "signing.properties")
val baenhiProjectProps = rootProject.file("signing.properties")
if (!baenhiPermanentProps.exists() && baenhiProjectProps.exists()) {
    runCatching {
        baenhiPermanentDir.mkdirs()
        baenhiRestrictPerms(baenhiPermanentDir, "rwx------")
        // Find the keystore the project properties point at (relative to
        // the project root), falling back to the conventional name.
        val legacyProps = Properties()
        baenhiProjectProps.inputStream().use { legacyProps.load(it) }
        val legacyStorePath = legacyProps.getProperty("storeFile") ?: "baenhi-release.jks"
        val legacyStore = File(legacyStorePath).let {
            if (it.isAbsolute) it else File(rootProject.projectDir, legacyStorePath)
        }.takeIf { it.exists() }
            ?: rootProject.file("baenhi-release.jks").takeIf { it.exists() }
        if (legacyStore != null) {
            val migratedStore = File(baenhiPermanentDir, legacyStore.name)
            if (!migratedStore.exists()) legacyStore.copyTo(migratedStore)
            baenhiRestrictPerms(migratedStore, "rw-------")
            // Point the migrated properties at the migrated keystore by
            // bare filename (resolved against ~/.config/baenhi).
            legacyProps.setProperty("storeFile", migratedStore.name)
            baenhiPermanentProps.outputStream().use {
                legacyProps.store(it, "Migrated automatically by Gradle from the project folder. DO NOT COMMIT.")
            }
        } else {
            baenhiProjectProps.copyTo(baenhiPermanentProps)
        }
        baenhiRestrictPerms(baenhiPermanentProps, "rw-------")
        println("Baenhi signing: auto-migrated signing.properties + keystore to $baenhiPermanentDir (permanent, survives project re-zips).")
    }.onFailure {
        println("Baenhi signing: auto-migration to $baenhiPermanentDir failed (${it.message}); using project signing.properties for this build.")
    }
} else if (baenhiPermanentProps.exists()) {
    // Properties migrated earlier but keystore missing there while the
    // project still has one: copy just the keystore across.
    val permanentProps = Properties()
    runCatching { baenhiPermanentProps.inputStream().use { permanentProps.load(it) } }
    val storeName = permanentProps.getProperty("storeFile") ?: "baenhi-release.jks"
    val permanentStore = File(storeName).let {
        if (it.isAbsolute) it else File(baenhiPermanentDir, storeName)
    }
    if (!permanentStore.exists()) {
        val projectStore = rootProject.file(File(storeName).name).takeIf { it.exists() }
            ?: rootProject.file("baenhi-release.jks").takeIf { it.exists() }
        if (projectStore != null) {
            runCatching {
                baenhiPermanentDir.mkdirs()
                baenhiRestrictPerms(baenhiPermanentDir, "rwx------")
                projectStore.copyTo(permanentStore)
                baenhiRestrictPerms(permanentStore, "rw-------")
                println("Baenhi signing: auto-copied keystore to $permanentStore (permanent location).")
            }
        }
    }
}
val baenhiSigningProps: Properties = Properties()
val baenhiPropsFile: File? = listOf(
    baenhiPermanentProps,
    File(System.getProperty("user.home"), ".baenhi/signing.properties"),
    baenhiProjectProps
).firstOrNull { it.exists() }
baenhiPropsFile?.inputStream()?.use { baenhiSigningProps.load(it) }
if (baenhiPropsFile == null && System.getenv("BAENHI_STORE_FILE") == null) {
    println(
        "Baenhi signing: no signing.properties found in ~/.config/baenhi/ or the project root. " +
            "Debug builds will use the default debug key; release packaging will fail. " +
            "One-time fix: run ./scripts/setup-signing.sh (creates the key directly in ~/.config/baenhi/)."
    )
}

val baenhiStoreFile: File? =
    (baenhiSigningProps.getProperty("storeFile") ?: System.getenv("BAENHI_STORE_FILE"))
        ?.let { path ->
            val f = File(path)
            when {
                f.isAbsolute -> f
                baenhiPropsFile != null -> File(baenhiPropsFile.parentFile, path)
                else -> rootProject.file(path)
            }
        }
        ?.takeIf { it.exists() }

android {
  namespace = "com.example.baenhi"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.example.baenhi"
    minSdk = 24
    targetSdk = 36
    // Keep both lines literal: the external apprelease script rewrites
    // versionName and increments versionCode by 1 on every release.
    // (versionCode previously stayed 18 across v2.7.3–v2.7.7 because the
    // zip overwrote this file each time, resetting the script's bump —
    // which made the in-app updater reject APKs as "not newer".)
    versionName = "2.8.0"
    versionCode = 20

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
            "Release signing key missing: no signing.properties + keystore in " +
                "~/.config/baenhi/ (permanent location) or the project root, and no " +
                "BAENHI_STORE_FILE env var. If the project root has them, Gradle " +
                "auto-migrates them to ~/.config/baenhi/ on configure; otherwise run " +
                "./scripts/setup-signing.sh once before building a release. " +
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
