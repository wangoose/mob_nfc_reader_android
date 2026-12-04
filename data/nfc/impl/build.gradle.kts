plugins {
  alias(libs.plugins.spotless)
  alias(libs.plugins.deepfine.android)
  alias(libs.plugins.deepfine.hilt)
}

android {
  namespace = "com.deepfine.nfc"
}

dependencies {
  implementation(projects.domain)
  implementation(projects.data.nfc.api)

  testImplementation(libs.junit4)
  testImplementation(libs.bundles.test.android.local)
}
