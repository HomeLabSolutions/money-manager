plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":places:domain:contract"))
    commonMainImplementation(project(":places:domain:model"))
}
