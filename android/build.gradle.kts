plugins {
  id("com.android.library")
  kotlin("android")
}

android {
  namespace = "io.shuttle.backpressed"
  compileSdk = 34

  defaultConfig {
    minSdk = 24
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kotlinOptions {
    jvmTarget = "17"
  }
}

dependencies {
  implementation(project(":tauri-android"))
  implementation("androidx.activity:activity-ktx:1.9.0")
}
