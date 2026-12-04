plugins {
  alias(libs.plugins.spotless)
  alias(libs.plugins.deepfine.presentation)
  alias(libs.plugins.deepfine.kotest)
}

android {
  namespace = "com.deepfine.editor"
}

dependencies {
  implementation(projects.presentation)
  implementation(projects.presentation.editor.api)
}
