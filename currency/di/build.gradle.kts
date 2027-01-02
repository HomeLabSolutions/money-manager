plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":core:network"))
    commonMainImplementation(project(":currency:data:contract"))
    commonMainImplementation(project(":currency:data:impl"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:impl"))
    commonMainImplementation(project(":currency:observer:contract"))
    commonMainImplementation(project(":currency:observer:impl"))
    commonMainImplementation(libs.ktor.client.core)
}
