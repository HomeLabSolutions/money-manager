import com.android.moneymanager.gradle.extensions.configureAndroidLint
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("moneymanager.domain")
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("com.android.lint")
    id("moneymanager.di")
}

kotlin {
    android {
        namespace = "com.d9tilov.android.user.data.impl"
        compileSdk = rootProject.extra["compileSdkVersion"] as Int
        minSdk = rootProject.extra["minSdkVersion"] as Int
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        configureAndroidLint(lint)
    }
}

dependencies {
    androidMainImplementation(platform(libs.firebase.bom))
    androidMainImplementation(libs.firebase.auth)

    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":core:database"))
    commonMainImplementation(project(":core:datastore"))
    commonMainImplementation(project(":user-info:data:contract"))
    commonMainImplementation(project(":user-info:domain:contract"))
    commonMainImplementation(project(":user-info:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    commonTestImplementation(kotlin("test"))
}
