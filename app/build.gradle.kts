plugins {
    alias(libs.plugins.lumen.android.application)
    alias(libs.plugins.lumen.android.application.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.lumen.hilt)
}

val keystorePath = providers.gradleProperty("lumenKeystorePath")

android {
    namespace = "sk.mpage.lumen"

    signingConfigs {
        if (keystorePath.isPresent) {
            create("release") {
                storeFile = file(keystorePath.get())
                storePassword = providers.gradleProperty("lumenKeystorePassword").get()
                keyAlias = providers.gradleProperty("lumenKeyAlias").get()
                keyPassword = providers.gradleProperty("lumenKeyPassword").get()
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    defaultConfig {
        applicationId = "sk.mpage.lumen"
        versionCode = 10
        versionName = "1.0.0"
    }
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    implementation(projects.core.work)
    implementation(projects.feature.awards)
    implementation(projects.feature.game)
    implementation(projects.feature.history)
    implementation(projects.feature.lobby)
    implementation(projects.feature.profile)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    testImplementation(projects.core.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
