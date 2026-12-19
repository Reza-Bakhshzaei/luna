
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Code Generation
    alias(libs.plugins.ksp) apply false

    // Dependency Injection
    alias(libs.plugins.hilt.android) apply false
}
