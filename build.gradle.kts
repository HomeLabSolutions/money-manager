import com.android.moneymanager.gradle.DependencySortingOptions.applyDependencySortingOptions
import com.android.moneymanager.gradle.DetektOptions.applyDetektOptions
import com.android.moneymanager.gradle.FormattingOptions.applyPrecheckOptions

// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://plugins.gradle.org/m2/")
    }
    dependencies {
        classpath(libs.firebase.crashlytics.gradle)
        classpath(libs.google.services)
    }
}

applyPrecheckOptions()
applyDetektOptions()
applyDependencySortingOptions()

allprojects {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}

extra["compileSdkVersion"] = 37
extra["compileSdkMinorVersion"] = 1
extra["minSdkVersion"] = 24
extra["targetSdkVersion"] = 36
extra["versionMajor"] = 1
extra["versionMinor"] = 6
extra["versionPatch"] = 1
extra["versionBuild"] = 1

tasks.named("clean", Delete::class) {
    description = "clean"
    delete(rootProject.layout.buildDirectory)
}

plugins {
    base
    alias(libs.plugins.androidx.baselineprofile) apply false
    alias(libs.plugins.buildconfig) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.deps.sorting)
    alias(libs.plugins.deps.unused) apply true
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.secrets.gradle.plugin) apply false
}

dependencyAnalysis {
    structure {
        bundle("paging-common") {
            primary(libs.paging.common)
            includeDependency("androidx.paging:paging-common-desktop")
        }
        bundle("room-paging") {
            primary(libs.room.paging)
            includeDependency("androidx.room:room-paging-android")
            includeDependency("androidx.room:room-paging-jvm")
        }
        bundle("room-runtime") {
            primary(libs.room.runtime)
            includeDependency("androidx.room:room-common")
            includeDependency("androidx.room:room-common-jvm")
            includeDependency("androidx.room:room-runtime-android")
            includeDependency("androidx.room:room-runtime-jvm")
        }
        bundle("sqlite-bundled") {
            primary(libs.sqlite.bundled)
            includeDependency("androidx.sqlite:sqlite-bundled-android")
            includeDependency("androidx.sqlite:sqlite-bundled-jvm")
        }
    }

    val fail = "fail"
    val ignore = "ignore"
    issues {
        all {
            onUnusedDependencies { severity(fail) }
            onUsedTransitiveDependencies { severity(ignore) }
            onIncorrectConfiguration { severity(ignore) }
            onCompileOnly { severity(ignore) }
            onRuntimeOnly { severity(ignore) }
            onUnusedAnnotationProcessors { severity(ignore) }
            onRedundantPlugins { severity(ignore) }
        }
    }
}
