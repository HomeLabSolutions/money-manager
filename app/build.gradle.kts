import java.util.Properties

plugins {
    id("moneymanager.android.application")
    id("moneymanager.android.application.compose")
    id("moneymanager.di")
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.detekt)
    alias(libs.plugins.secrets.gradle.plugin)
}

secrets {
    propertiesFileName = "keystore.properties"
    defaultPropertiesFileName = "local.defaults.properties"
    ignoreList.addAll(listOf("keyAlias", "keyPassword", "storeFile", "storePassword"))
}

val keystorePropertiesFile: File = rootProject.file("keystore.properties")
val releaseKeystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
val releaseBuildTypeName = "release"
val debugBuildTypeName = "debug"
val appNamePlaceholder = "appName"

android {

    signingConfigs {
        create(releaseBuildTypeName) {
            if (!releaseKeystorePath.isNullOrBlank()) {
                storeFile = file(releaseKeystorePath)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            } else if (keystorePropertiesFile.exists()) {
                val keystoreProperties = Properties()
                keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(keystoreProperties["storeFile"]!!)
                storePassword = keystoreProperties["storePassword"] as String
            } else {
                println(
                    "Warning: keystore.properties file not found. Release signing configuration will not be applied.",
                )
            }
        }
        getByName(debugBuildTypeName) {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    namespace = "com.d9tilov.moneymanager"

    defaultConfig {

        applicationId = "com.d9tilov.moneymanager"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val versionMajor = rootProject.extra["versionMajor"] as Int
        val versionMinor = rootProject.extra["versionMinor"] as Int
        val versionPatch = rootProject.extra["versionPatch"] as Int
        val versionBuild = rootProject.extra["versionBuild"] as Int
        versionCode = 1000 * (1000 * versionMajor + 100 * versionMinor + versionPatch) + versionBuild
        versionName = "$versionMajor.$versionMinor.$versionPatch.$versionBuild"

        vectorDrawables.useSupportLibrary = true

        javaCompileOptions {
            annotationProcessorOptions {
                arguments +=
                    mapOf(
                        "room.incremental" to "true",
                        "room.schemaLocation" to "$projectDir/schemas",
                    )
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            if (!releaseKeystorePath.isNullOrBlank() || keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName(releaseBuildTypeName)
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            manifestPlaceholders[appNamePlaceholder] = "Money Manager"
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
            isDebuggable = true
            manifestPlaceholders[appNamePlaceholder] = "Money Manager debug"
            signingConfig = signingConfigs.getByName(debugBuildTypeName)
        }
    }

    if (project.hasProperty("devBuild")) {
        splits.abi.isEnable = false
    }
}

androidComponents {
    onVariants { variant ->
        variant.androidTest
            ?.sources
            ?.assets
            ?.addStaticSourceDirectory("../core/database/schemas")
    }
}

dependencies {
    implementation(project(":analytics:di"))
    implementation(project(":analytics:domain"))
    implementation(project(":backup:data:impl"))
    implementation(project(":backup:di"))
    implementation(project(":backup:domain:contract"))
    implementation(project(":backup:domain:impl"))
    implementation(project(":billing:di"))
    implementation(project(":billing:domain:contract"))
    implementation(project(":billing:domain:impl"))
    implementation(project(":budget:data:impl"))
    implementation(project(":budget:di"))
    implementation(project(":budget:domain:impl"))
    implementation(project(":budget:ui"))
    implementation(project(":category:data:impl"))
    implementation(project(":category:di"))
    implementation(project(":category:domain:contract"))
    implementation(project(":category:domain:impl"))
    implementation(project(":category:domain:model"))
    implementation(project(":category:ui"))
    implementation(project(":core:common"))
    implementation(project(":core:common-android"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":currency:data:impl"))
    implementation(project(":currency:di"))
    implementation(project(":currency:domain:contract"))
    implementation(project(":currency:domain:impl"))
    implementation(project(":currency:domain:model"))
    implementation(project(":currency:observer:contract"))
    implementation(project(":currency:observer:impl"))
    implementation(project(":currency:ui"))
    implementation(project(":incomeexpense:ui"))
    implementation(project(":insights:data:impl"))
    implementation(project(":insights:di"))
    implementation(project(":insights:domain:impl"))
    implementation(project(":insights:presentation"))
    implementation(project(":notification"))
    implementation(project(":notification:domain"))
    implementation(project(":places:data:impl"))
    implementation(project(":places:di"))
    implementation(project(":places:domain:impl"))
    implementation(project(":places:domain:model"))
    implementation(project(":profile:ui"))
    implementation(project(":settings:ui"))
    implementation(project(":statistics:ui"))
    implementation(project(":transaction:data:impl"))
    implementation(project(":transaction:di"))
    implementation(project(":transaction:domain:contract"))
    implementation(project(":transaction:domain:impl"))
    implementation(project(":transaction:regular:data:impl"))
    implementation(project(":transaction:regular:di"))
    implementation(project(":transaction:regular:ui"))
    implementation(project(":transaction:ui"))
    implementation(project(":user-info:data:impl"))
    implementation(project(":user-info:di"))
    implementation(project(":user-info:domain:contract"))
    implementation(project(":user-info:domain:model"))
    implementation(project(":widget:di"))
    implementation(project(":widget:domain:contract"))
    implementation(project(":widget:domain:impl"))
    implementation(project(":widget:ui"))
    implementation(libs.activity)
    implementation(libs.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.work.runtime)
    implementation(libs.coil.core)
    implementation(libs.coil.network.cache.control)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.singleton)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.config)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.ui.auth)
    implementation(libs.googleid)
    implementation(libs.kermit)
    implementation(libs.kermit.core)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.datetime)
    implementation(libs.material)
    implementation(libs.metro.viewmodel)
    implementation(libs.metro.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.play.services.location)

    runtimeOnly(libs.androidx.credentials.play.services.auth)
    runtimeOnly(libs.profileinstaller)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk.core)

    androidTestImplementation(project(":backup:domain:model"))
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.paging.common)
    androidTestImplementation(libs.room.runtime.android)
}

apply(plugin = "moneymanager.android.application.baseline-profile")

if (providers.gradleProperty("startupBenchmark").orNull == "true") {
    apply(plugin = "moneymanager.android.application.startup-benchmark")
}

@OptIn(dev.zacsweers.metro.gradle.ExperimentalMetroGradleApi::class)
metro {
    hiddenDependencies {
        checkOnCompile.set(true)
    }
}
