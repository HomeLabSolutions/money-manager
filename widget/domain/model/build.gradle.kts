plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":transaction:domain:model"))
}
