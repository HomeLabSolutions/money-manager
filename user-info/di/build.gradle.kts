plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":user-info:data:contract"))
    commonMainImplementation(project(":user-info:data:impl"))
    commonMainImplementation(project(":user-info:domain:contract"))
    commonMainImplementation(project(":user-info:domain:impl"))
}
