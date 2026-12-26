plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":places:domain:model"))
}
