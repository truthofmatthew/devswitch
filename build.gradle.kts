plugins {
    id("com.android.application") version "8.13.2" apply false
    // AGP 8.x has no built-in Kotlin support, so the Kotlin Android plugin is applied explicitly.
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
