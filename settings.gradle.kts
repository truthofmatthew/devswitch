pluginManagement {
    repositories {
        google()
        // Google's Maven answers 404 from Iran, so the Android Gradle plugin comes from Myket's mirror of it.
        maven("https://maven.myket.ir") { content { includeGroupByRegex("(androidx|com\\.android|com\\.google\\.android)(\\..*)?") } }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        maven("https://maven.myket.ir") { content { includeGroupByRegex("(androidx|com\\.android|com\\.google\\.android)(\\..*)?") } }
        mavenCentral()
    }
}
rootProject.name = "devswitch"
include(":app")
