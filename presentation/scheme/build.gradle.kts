plugins {
  alias(libs.plugins.spotless)
  alias(libs.plugins.deepfine.presentation)
}

android {
  namespace = "com.deepfine.scheme"
}

dependencies {
  implementation(projects.presentation)
  implementation(projects.presentation.home.api)
  implementation(projects.presentation.editor.api)

  implementation(libs.splashScreen)
  implementation(libs.androidx.compose.navigation3.viewModel)
}
