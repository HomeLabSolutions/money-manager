plugins {
    id("moneymanager.android.library")
    id("moneymanager.di")
}

android {
    namespace = "com.d9tilov.android.currency.di"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":currency:data:contract"))
    implementation(project(":currency:data:impl"))
    implementation(project(":currency:data:remote"))
    implementation(project(":currency:domain:contract"))
    implementation(project(":currency:domain:impl"))
    implementation(project(":currency:observer:contract"))
    implementation(project(":currency:observer:impl"))
    implementation(libs.ktor.client.core)
}
