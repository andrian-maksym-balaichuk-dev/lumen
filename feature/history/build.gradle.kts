plugins {
    alias(libs.plugins.lumen.android.feature)
}

android {
    namespace = "sk.mpage.lumen.feature.history"
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
