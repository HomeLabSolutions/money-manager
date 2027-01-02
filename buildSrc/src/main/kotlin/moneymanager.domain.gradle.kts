import com.android.moneymanager.gradle.extensions.buildLibs

plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

pluginManager.apply(
    buildLibs.plugins.deps.unused
        .get()
        .pluginId,
)

kotlin {
    jvmToolchain(
        buildLibs.versions.java
            .get()
            .toInt(),
    )
    jvm()
    iosArm64()
    iosSimulatorArm64()
    sourceSets.commonMain.dependencies {
        implementation(buildLibs.kotlin.stdlib)
    }
}
