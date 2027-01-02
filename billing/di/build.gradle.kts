plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":billing:domain:contract"))
    commonMainImplementation(project(":billing:domain:impl"))
}
