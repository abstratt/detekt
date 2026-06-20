rootProject.name = "build-logic"

plugins {
    // Develocity removed for the Gradle 10 Provider API preview migration (see root settings.gradle.kts).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        gradlePluginPortal()
    }

    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

val isCiBuild = providers.environmentVariable("CI").isPresent

// Develocity remote build cache removed alongside the develocity plugin. Keep local cache only.
buildCache {
    local {
        isEnabled = !isCiBuild
    }
}
