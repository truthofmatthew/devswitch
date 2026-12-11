pluginManagement {
    repositories {
        google()
        // Google's Maven answers 404 from Iran, so the Android build tools come from Myket's mirror of it.
        maven("https://maven.myket.ir") { content { includeGroupByRegex("(androidx|com\\.android|com\\.google\\.android|com\\.google\\.testing)(\\..*)?") } }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        maven("https://maven.myket.ir") { content { includeGroupByRegex("(androidx|com\\.android|com\\.google\\.android|com\\.google\\.testing)(\\..*)?") } }
        mavenCentral()
    }
}
rootProject.name = "devswitch"
include(":app")
