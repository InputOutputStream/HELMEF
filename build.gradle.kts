// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false

    // Add the dependency for the Google services Gradle plugin
    id("com.google.gms.google-services") version "4.4.2" apply false
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin) apply false

    alias(libs.plugins.compose.compiler) apply false // compose
}

buildscript {
    repositories {
        google()
        mavenCentral()
        //maven { url 'https://api.mapbox.com/downloads/v2/releases/maven' }
    }
    dependencies {
        classpath ("com.android.tools.build:gradle:8.1.4")
        classpath ("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.10")
        //classpath ("com.android.tools.build:gradle:8.7.3")
    }
}

