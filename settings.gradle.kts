@file:Suppress("UnstableApiUsage")
rootProject.name = "mob_nfc_reader_android"

pluginManagement {
  includeBuild("build-logic")

  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    maven(url = "https://www.jitpack.io")
  }
}

include(
  ":app",
  ":buildconfig",
  ":buildconfig-stub",
  ":domain",
  ":data",
  ":data:network:api",
  ":data:network:impl",
  ":data:nfc:api",
  ":data:nfc:impl",
  ":navigator",
  ":presentation",
  ":presentation:scheme",
  ":presentation:home:api",
  ":presentation:home:impl",
  ":presentation:editor:api",
  ":presentation:editor:impl",
)

gradle.startParameter.excludedTaskNames.addAll(listOf(":build-logic:convention:testClasses"))
