plugins {
    id("moneymanager.android.library")
    id("moneymanager.android.library.compose")
    id("moneymanager.di")
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.d9tilov.android.common.android"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":places:domain:model"))
    implementation(libs.accompanist.permissions)
    implementation(libs.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.lifecycle.viewmodel.compose.android)
    implementation(libs.androidx.work.runtime)
    implementation(libs.appcompat)
    implementation(libs.datastore)
    implementation(libs.datastore.core)
    implementation(libs.datastore.preferences.core)
    implementation(libs.kermit)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.datetime)
    implementation(libs.navigation.common)
    implementation(libs.navigation.runtime)
    implementation(libs.play.services.location)

    testImplementation(libs.junit)
    testImplementation(libs.mockk.core)
}
