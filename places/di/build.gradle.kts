plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":core:network"))
    commonMainImplementation(project(":places:data:contract"))
    commonMainImplementation(project(":places:data:impl"))
    commonMainImplementation(project(":places:domain:contract"))
    commonMainImplementation(project(":places:domain:impl"))
    commonMainImplementation(libs.ktor.client.core)
}
