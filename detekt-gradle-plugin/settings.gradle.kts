rootProject.name = "detekt-gradle-plugin"

pluginManagement {
    includeBuild("../build-logic")
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        exclusiveContent {
            forRepository {
                google()
            }
            filter {
                includeGroupAndSubgroups("com.android")
                includeGroup("androidx.databinding")
                includeGroup("com.google.testing.platform")
            }
        }
        exclusiveContent {
            forRepository {
                maven("https://repo.gradle.org/artifactory/libs-releases/")
            }
            filter {
                includeModule("org.gradle.experimental", "gradle-public-api")
            }
        }
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

plugins {
    // Develocity removed for the Gradle 10 Provider API preview migration (see root settings.gradle.kts).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("com.autonomousapps.build-health") version "3.15.0"
    // Kotlin plugin must be added to classpath to support build-health analysis
    id("org.jetbrains.kotlin.jvm") version "2.4.0" apply false
}

val isCiBuild = providers.environmentVariable("CI").isPresent

// Develocity remote build cache removed alongside the develocity plugin. Keep local cache only.
buildCache {
    local {
        isEnabled = !isCiBuild
    }
}
