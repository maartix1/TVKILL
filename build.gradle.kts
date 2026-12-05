buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Pin the Kotlin compiler used by AGP's built-in Kotlin support.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}

plugins {
    id("com.android.application") version "9.5.0" apply false
}
