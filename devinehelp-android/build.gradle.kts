import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
}

val keystorePropsFile = file("keystore.properties")
val keystoreProps = Properties().apply {
  if (keystorePropsFile.exists()) {
    keystorePropsFile.inputStream().use { load(it) }
  }
}

android {
  namespace = "com.devinehelp.app"
  compileSdk { version = release(37) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.devinehelp.app"
    minSdk = 26
    targetSdk = 37
    versionCode = 1
    versionName = "1.0.0"
  }

  signingConfigs {
    create("release") {
      val storeFilePath = keystoreProps.getProperty("storeFile")
      if (!storeFilePath.isNullOrBlank()) {
        storeFile = file(storeFilePath)
        storePassword = keystoreProps.getProperty("storePassword")
        keyAlias = keystoreProps.getProperty("keyAlias")
        keyPassword = keystoreProps.getProperty("keyPassword")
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
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
}

val syncDevinehelpWebAssets = tasks.register<Copy>("syncDevinehelpWebAssets") {
  from(rootProject.file("dist"))
  into(layout.projectDirectory.dir("src/main/assets/www"))
}

tasks.named("preBuild") {
  dependsOn(syncDevinehelpWebAssets)
}

dependencies {
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.kotlinx.coroutines.android)
}
