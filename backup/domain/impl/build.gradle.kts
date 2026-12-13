plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":backup:domain:contract"))
    commonMainImplementation(project(":backup:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
