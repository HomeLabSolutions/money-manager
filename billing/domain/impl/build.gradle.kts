plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":billing:domain:contract"))
    commonMainImplementation(project(":billing:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
