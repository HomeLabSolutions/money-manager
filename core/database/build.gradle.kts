import com.android.moneymanager.gradle.extensions.configureAndroidLint
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinMetadataTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("com.android.lint")
    id("moneymanager.di")
    alias(libs.plugins.deps.unused)
    alias(libs.plugins.ksp)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    android {
        namespace = "com.d9tilov.android.database"
        compileSdk = rootProject.extra["compileSdkVersion"] as Int
        minSdk = rootProject.extra["minSdkVersion"] as Int
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        configureAndroidLint(lint)
    }
    jvm()
    iosArm64()
    iosSimulatorArm64()

    targets.configureEach {
        if (this !is KotlinMetadataTarget) {
            dependencies.add("ksp${name.replaceFirstChar(Char::uppercaseChar)}", libs.room.compiler)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(libs.kotlin.stdlib)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.room.paging)
            implementation(libs.room.runtime)
        }
        iosMain.dependencies {
            implementation(libs.sqlite.bundled)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.sqlite.bundled)
        }
        jvmTest.dependencies {
            implementation(libs.junit)
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// lintAndroidMain already analyzes commonMain + androidMain (where KSP emits @Generated);
// KSP's jvmMain codegen omits @Generated and triggers false RestrictedApi errors on Room internals.
val disabledJvmLintTasks =
    setOf(
        "lintAnalyzeJvmMain",
        "lintAnalyzeJvmTest",
        "lintJvm",
        "lintReportJvm",
        "lintVitalAnalyzeJvmMain",
        "lintVitalJvm",
        "lintVitalReportJvm",
    )

tasks.configureEach {
    if (name in disabledJvmLintTasks) {
        enabled = false
    }
}
