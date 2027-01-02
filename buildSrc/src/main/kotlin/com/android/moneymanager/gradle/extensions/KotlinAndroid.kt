package com.android.moneymanager.gradle.extensions

/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Lint
import org.gradle.api.Project
import org.gradle.api.artifacts.transform.InputArtifact
import org.gradle.api.artifacts.transform.TransformAction
import org.gradle.api.artifacts.transform.TransformOutputs
import org.gradle.api.artifacts.transform.TransformParameters
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.extra
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.gradle.dsl.KotlinBaseExtension

/**
 * Configure base Kotlin with Android options
 */
internal fun Project.configureKotlinAndroid(extension: CommonExtension) {
    extension.apply {
        compileSdk = rootProject.extra.get("compileSdkVersion") as Int
        compileSdkMinor = rootProject.extra.get("compileSdkMinorVersion") as Int

        defaultConfig.minSdk = rootProject.extra.get("minSdkVersion") as Int

        compileOptions.apply {
            isCoreLibraryDesugaringEnabled = true
            sourceCompatibility(buildLibs.versions.java.get())
            targetCompatibility(buildLibs.versions.java.get())
        }

        configureAndroidLint(lint)
    }

    configureKotlin()

    dependencies {
        add("coreLibraryDesugaring", buildLibs.java.desugaring.get())
    }
}

fun Project.configureKmpAndroid(
    target: KotlinMultiplatformAndroidLibraryTarget,
    namespace: String,
    enableAndroidResources: Boolean = false,
) {
    target.apply {
        this.namespace = namespace
        compileSdk {
            version =
                release(rootProject.extra.get("compileSdkVersion") as Int) {
                    minorApiLevel = rootProject.extra.get("compileSdkMinorVersion") as Int
                }
        }
        minSdk = rootProject.extra.get("minSdkVersion") as Int
        androidResources.enable = enableAndroidResources
        configureAndroidLint(lint)
    }

    dependencies.registerTransform(AndroidClassesJarToJarTransform::class.java) {
        from.attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, "android-classes-jar")
        to.attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
    }
}

@DisableCachingByDefault(because = "expose AGP android-classes-jar as jar for dependency-analysis on KMP androidMain")
abstract class AndroidClassesJarToJarTransform : TransformAction<TransformParameters.None> {
    @get:InputArtifact
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val inputArtifact: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        outputs.file(inputArtifact)
    }
}

fun Project.configureAndroidLint(lint: Lint) {
    lint.apply {
        lintConfig = rootProject.file("config/lint/lint.xml")
        warningsAsErrors = true
        abortOnError = true
        ignoreWarnings = false
        checkDependencies = true
        checkAllWarnings = true
        checkTestSources = true
        enable += listOf("StopShip", "TypographyQuotes", "UnusedAttribute")
        disable +=
            listOf(
                "VectorPath",
                "NewerVersionAvailable",
                "GradleDependency",
                "AndroidGradlePluginVersion",
            )
    }
}

/**
 * Configure base Kotlin options
 */
private fun Project.configureKotlin() {
    dependencies {
        implementation(buildLibs.kotlin.stdlib)
    }
    extensions.configure<KotlinBaseExtension> {
        jvmToolchain(
            buildLibs.versions.java
                .get()
                .toInt(),
        )
    }
}
