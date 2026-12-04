import com.android.build.api.dsl.ApplicationExtension
import com.deepfine.convention.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

class ApplicationConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    with(target) {
      pluginManager.apply("com.android.application")

      configureKotlinAndroid(extensions.getByType<ApplicationExtension>())
    }
  }
}
