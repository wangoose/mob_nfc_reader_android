plugins {
  alias(libs.plugins.spotless)
  alias(libs.plugins.deepfine.jvm)
}

dependencies {
  implementation(projects.domain)

  implementation(libs.kotlinx.coroutine.core)
}
