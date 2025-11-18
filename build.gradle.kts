// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Plugin Android pour les applications
    alias(libs.plugins.android.application) apply false

    // Plugin Kotlin pour Android
    alias(libs.plugins.kotlin.android) apply false

    // Plugin pour Jetpack Compose (si vous l'utilisez)
    alias(libs.plugins.kotlin.compose) apply false

    // Plugin pour KSP (Processeur d'annotations Kotlin)
    alias(libs.plugins.ksp) apply false  // Votre alias est "ksp"
    alias(libs.plugins.hilt) apply false // Votre alias est "hilt"
    alias(libs.plugins.google.services) apply false

}
