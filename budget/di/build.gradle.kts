plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":budget:data:contract"))
            implementation(project(":budget:data:impl"))
            implementation(project(":budget:domain:contract"))
            implementation(project(":budget:domain:impl"))
        }
    }
}
