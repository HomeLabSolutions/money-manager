plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":transaction:data:contract"))
    commonMainImplementation(project(":transaction:data:impl"))
    commonMainImplementation(project(":transaction:domain:contract"))
    commonMainImplementation(project(":transaction:domain:impl"))
}
