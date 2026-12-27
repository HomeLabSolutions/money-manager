plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":insights:domain:contract"))
    commonMainImplementation(project(":insights:domain:model"))
    commonMainImplementation(project(":transaction:domain:contract"))
    commonMainImplementation(project(":transaction:domain:model"))
    commonMainImplementation(project(":user-info:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
