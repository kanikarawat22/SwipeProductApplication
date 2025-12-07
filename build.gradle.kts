// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    // Existing TOML aliases
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // **CHANGE THIS VERSION**
    alias(libs.plugins.ksp) apply false
}