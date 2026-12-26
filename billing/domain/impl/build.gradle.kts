plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":billing:domain:contract"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
}
