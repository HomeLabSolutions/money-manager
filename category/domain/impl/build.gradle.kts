plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":category:domain:contract"))
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
