plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:observer:contract"))
}
