plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":category:domain:contract"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":transaction:regular:data:contract"))
    commonMainImplementation(project(":transaction:regular:data:impl"))
    commonMainImplementation(project(":transaction:regular:domain:contract"))
    commonMainImplementation(project(":transaction:regular:domain:impl"))
}
