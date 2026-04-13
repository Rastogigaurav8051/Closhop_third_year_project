// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // The 'kotlin.compose' plugin is a compiler plugin, not a Gradle plugin, and should not be applied here.
    // The Android Gradle Plugin handles it via the 'buildFeatures { compose = true }' flag.
}
