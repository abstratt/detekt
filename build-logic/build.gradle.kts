plugins {
    `kotlin-dsl`
}

dependencies {
    // libs.develocity.plugin removed: develocity is incompatible with the Gradle 10 Provider API
    // preview distribution (see root settings.gradle.kts) and is no longer applied.
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.vanniktech.mavenPublish.plugin)
    implementation(libs.semver4j)
    implementation(libs.breadmoirai.githubRelease.plugin)
    implementation(libs.dokka.plugin)
}

kotlin {
    @Suppress("MagicNumber")
    jvmToolchain(17)

    compilerOptions {
        allWarningsAsErrors = providers.gradleProperty("warningsAsErrors").orNull.toBoolean()
    }
}
