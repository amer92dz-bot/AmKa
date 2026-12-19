plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.amka.ubayusuf"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.amka.ubayusuf"
    minSdk = 24
    targetSdk = 36
    versionCode = (project.findProperty("amkaVersionCode") as String?)?.toIntOrNull() ?: 1
    versionName = (project.findProperty("amkaVersionName") as String?) ?: "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  val legacyStorePassword = System.getenv("STORE_PASSWORD")?.takeIf { it.isNotBlank() }
  val legacyKeystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
  val legacyKeyPassword = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() }
  val useLegacyReleaseSigning = legacyStorePassword != null

  val releaseKeystorePath =
    System.getenv("RELEASE_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
      ?: "${rootDir}/release.keystore"
  val releaseKeystoreFile = file(releaseKeystorePath)
  val releaseStorePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
  val releaseKeyAlias =
    System.getenv("RELEASE_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "amka-release"
  val releaseKeyPassword = System.getenv("RELEASE_KEY_PASSWORD")?.takeIf { it.isNotBlank() }

  val hasValidReleaseSigning =
    if (useLegacyReleaseSigning) {
      file(legacyKeystorePath).exists() && legacyKeyPassword != null
    } else {
      releaseKeystoreFile.exists() && releaseStorePassword != null && releaseKeyPassword != null
    }

  signingConfigs {
    create("release") {
      if (useLegacyReleaseSigning) {
        storeFile = file(legacyKeystorePath)
        storePassword = legacyStorePassword
        keyAlias = "upload"
        keyPassword = legacyKeyPassword
      } else if (hasValidReleaseSigning) {
        storeFile = releaseKeystoreFile
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
      ndk {
        abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86_64")
      }
    }
  }

  val releaseSigningErrorMessage =
    "Release signing is not configured. Provide an existing keystore at RELEASE_KEYSTORE_PATH " +
      "(default: release.keystore) and non-empty RELEASE_KEYSTORE_PASSWORD, RELEASE_KEY_ALIAS, " +
      "and RELEASE_KEY_PASSWORD environment variables."
  tasks
    .matching {
      it.name == "preReleaseBuild" ||
        it.name == "validateSigningRelease" ||
        it.name == "assembleRelease" ||
        it.name == "bundleRelease"
    }
    .configureEach {
      doFirst {
        if (!hasValidReleaseSigning) {
          throw GradleException(releaseSigningErrorMessage)
        }
      }
    }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    isCoreLibraryDesugaringEnabled = true
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all { test ->
        val preCachedM2 = file("/home/appuser/.m2/repository")
        if (preCachedM2.exists() && System.getProperty("maven.repo.local").isNullOrBlank()) {
          test.systemProperty("maven.repo.local", preCachedM2.absolutePath)
        }
      }
    }
  }
  sourceSets {
    getByName("debug").assets.directories.add("$projectDir/schemas")
  }
  tasks.matching { it.name == "mergeDebugAssets" }.configureEach {
    dependsOn(tasks.matching { it.name == "kspDebugKotlin" })
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  packaging {
    jniLibs {
      useLegacyPackaging = true
      excludes += listOf("**/libsignal_jni_testing.so")
    }
    resources {
      excludes +=
        listOf(
          "**/*.dylib",
          "**/*.dll",
          "/*.dylib",
          "/*.dll",
          "**/libsignal_jni_testing.so",
          "assets/acknowledgments/libsignal-testing.md",
          "META-INF/*.kotlin_module",
        )
    }
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

// Google Services Gradle plugin processes app/google-services.json with strict package matching.

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.annotation)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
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
  implementation(libs.androidx.sqlite)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.play.services.auth)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.serialization.json)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  implementation(libs.sqlcipher.android)
  implementation(libs.libsignal.android)
  coreLibraryDesugaring(libs.desugar.jdk.libs)

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.room.testing)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
