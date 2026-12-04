plugins {
  alias(libs.plugins.spotless)
  alias(libs.plugins.deepfine.presentation)
}

android {
  namespace = "com.deepfine.home"
}

dependencies {
  implementation(projects.presentation)
  implementation(projects.presentation.home.api)
}
