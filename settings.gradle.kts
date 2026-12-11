rootProject.name = "mytop-naming"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

// Versions from names and files: parsing, compareLoose, and choosing a release (plain JVM).
include(":version")
