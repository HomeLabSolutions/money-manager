plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("moneymanager.di")
    alias(libs.plugins.deps.unused)
}

kotlin {
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.bignum)
            implementation(libs.kotlin.stdlib)
            implementation(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.junit)
        }
    }
}
