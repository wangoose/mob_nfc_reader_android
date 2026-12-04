plugins {
  `kotlin-dsl`
}

kotlin {
  jvmToolchain(21)
}

dependencies {
  compileOnly(libs.android.gradlePlugin)
  compileOnly(libs.kotlin.gradlePlugin)
  compileOnly(libs.compose.gradlePlugin)
  compileOnly(libs.ksp.gradlePlugin)
  compileOnly(libs.spotless.composeRuleset)
}

gradlePlugin {
  plugins {
    register("ApplicationPlugin") {
      id = "com.deepfine.application"
      implementationClass = "ApplicationConventionPlugin"
    }

    register("PresentationPlugin") {
      id = "com.deepfine.presentation.plugin"
      implementationClass = "PresentationConventionPlugin"
    }

    register("JvmPlugin") {
      id = "com.deepfine.jvm.plugin"
      implementationClass = "JvmConventionPlugin"
    }

    register("AndroidPlugin") {
      id = "com.deepfine.android.plugin"
      implementationClass = "AndroidConventionPlugin"
    }

    register("HiltPlugin") {
      id = "com.deepfine.hilt.plugin"
      implementationClass = "HiltConventionPlugin"
    }

    register("ComposePlugin") {
      id = "com.deepfine.compose.plugin"
      implementationClass = "ComposeConventionPlugin"
    }

    register("KotestPlugin") {
      id = "com.deepfine.kotest.plugin"
      implementationClass = "KotestConventionPlugin"
    }
  }
}
