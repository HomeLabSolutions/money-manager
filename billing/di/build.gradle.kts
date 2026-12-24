plugins {
    id("moneymanager.android.library")
    id("moneymanager.di")
}

android {
    namespace = "com.d9tilov.android.billing.di"
}

dependencies {
    implementation(project(":billing:domain:contract"))
    implementation(project(":billing:domain:impl"))
}
