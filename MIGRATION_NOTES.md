# Migration Notes

Curated analysis of the scanner/`apply_migrations.py` deferrals. All residual hits were
reviewed against `migration-data.json` (pair `g94-to-PAPI-20260204`) and the receiver-type
ladder in `tasks/06-migrate-build-scripts.md`. None are real Provider API migration sites —
they are documented below as false positives.

## False positives — `SourceTask` accessors (not migrated in this pair)

Root cause: every hit below is a `setSource` / `setIncludes` / `setExcludes` / `getSource`
call whose **receiver is `dev.detekt.gradle.Detekt` or `dev.detekt.gradle.DetektCreateBaselineTask`**,
both of which extend `org.gradle.api.tasks.SourceTask`. These `source` / `includes` / `excludes`
members are inherited from `SourceTask`, and **`SourceTask` has no entry in
`migration-data.json`** for this pair — those properties were not converted to the lazy
Provider API. The scanner flagged them only because the bare method names `setSource` /
`setIncludes` / `setExcludes` / `getSource` also exist on the unrelated types
`org.gradle.external.javadoc.MinimalJavadocOptions.source` and
`org.gradle.testing.jacoco.plugins.JacocoTaskExtension.{includes,excludes}` (matched by name,
not receiver). Leave all of these unchanged.

### `detekt-gradle-plugin/src/functionalTest/kotlin/dev/detekt/gradle/DetektTaskDslSpec.kt`
DSL inside a Kotlin string literal; the configured task is `task<dev.detekt.gradle.Detekt>` (a `SourceTask`).
- line 523 [Cat-A]: `setSource` — `SourceTask.setSource` on a `dev.detekt.gradle.Detekt` task; not a `MinimalJavadocOptions` accessor and not in migration data.
  - source: `                setSource(files("${"$"}projectDir"))`
- line 524 [Cat-A]: `setIncludes` — `SourceTask.setIncludes` on a `dev.detekt.gradle.Detekt` task; not the `JacocoTaskExtension.includes` accessor and not in migration data.
  - source: `                setIncludes(listOf("**/*.kt", "**/*.kts"))`
- line 525 [Cat-A]: `setExcludes` — `SourceTask.setExcludes` on a `dev.detekt.gradle.Detekt` task; not the `JacocoTaskExtension.excludes` accessor and not in migration data.
  - source: `                setExcludes(listOf("build/"))`

### `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt`
- line 212 [Cat-B]: `getSource` — override of `SourceTask.getSource()` returning `FileTree` (unchanged in Gradle 10); `SourceTask.source` is not in migration data, not `MinimalJavadocOptions.source`.
  - source: `    override fun getSource(): FileTree = super.getSource()`

### `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/DetektCreateBaselineTask.kt`
- line 185 [Cat-B]: `getSource` — override of `SourceTask.getSource()` returning `FileTree` (unchanged in Gradle 10); `SourceTask.source` is not in migration data, not `MinimalJavadocOptions.source`.
  - source: `    override fun getSource(): FileTree = super.getSource()`

### `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/internal/DetektPlain.kt`
Receivers `detektTask` / `it` are `dev.detekt.gradle.Detekt` and `dev.detekt.gradle.DetektCreateBaselineTask` (both `SourceTask`).
- line 22 [Cat-A]: `setSource` — `SourceTask.setSource` on a `dev.detekt.gradle.Detekt` task; not `MinimalJavadocOptions.source` and not in migration data.
  - source: `            detektTask.setSource(existingInputDirectoriesProvider(project, extension))`
- line 23 [Cat-A]: `setIncludes` — `SourceTask.setIncludes` on a `dev.detekt.gradle.Detekt` task; not `JacocoTaskExtension.includes` and not in migration data.
  - source: `            detektTask.setIncludes(DetektPlugin.defaultIncludes)`
- line 24 [Cat-A]: `setExcludes` — `SourceTask.setExcludes` on a `dev.detekt.gradle.Detekt` task; not `JacocoTaskExtension.excludes` and not in migration data.
  - source: `            detektTask.setExcludes(DetektPlugin.defaultExcludes)`
- line 35 [Cat-A]: `setSource` — `SourceTask.setSource` on a `dev.detekt.gradle.DetektCreateBaselineTask` task; not `MinimalJavadocOptions.source` and not in migration data.
  - source: `            it.setSource(existingInputDirectoriesProvider(project, extension))`

## UNRESOLVED BLOCKER (task 07) — Shadow plugin incompatible with the preview distribution

`./gradlew help` cannot pass against the `g94-to-PAPI-20260204` preview distribution
(`gradle-provider-api-20260204140400`, reports version `9.5.0`). Failure:

    java.lang.NoSuchMethodError:
      'org.gradle.api.artifacts.Configuration
       org.gradle.api.artifacts.Configuration.extendsFrom(org.gradle.api.provider.Provider[])'
      at com.github.jengelman.gradle.plugins.shadow.internal.GradleCompatKt.extendsFromCompat(GradleCompat.kt:73)
      at com.github.jengelman.gradle.plugins.shadow.ShadowJavaPlugin.apply(ShadowJavaPlugin.kt:36)

Root cause (preview-distribution API change vs. precompiled third-party plugin):
- The preview distro's `org.gradle.api.artifacts.Configuration` declares
  `extendsFrom(Provider<? extends Configuration>)` as a **single-argument** method
  (verified via `javap` on `gradle-core-api-9.5.0.jar` in the preview).
- The Shadow plugin `com.gradleup.shadow:9.4.2` (latest release) compiled against the
  **varargs** form `extendsFrom(Provider<? extends Configuration>...)`. Its
  `GradleCompat.extendsFromCompat` calls the varargs overload whenever
  `GradleVersion.current() >= 9.4.0` (verified via `javap` on the plugin jar). The preview
  reports `9.5.0`, so Shadow takes that branch and hits the now-absent varargs method.

Why this is not fixable in-scope:
- It is a binary incompatibility inside a precompiled third-party plugin, not a Provider API
  usage in detekt's own build scripts — no build-script edit can add the missing method.
- 9.4.2 is the latest published Shadow; no released version targets the preview's new
  single-arg `extendsFrom(Provider)` signature, so a version bump cannot fix it.
- Shadow is load-bearing: it is applied in 6 modules (detekt-cli, detekt-compiler-plugin,
  detekt-kotlin-analysis-api[-standalone], detekt-generator, ktlint-repackage) and its
  `shadowJar` artifact is consumed across the build (CLI dist zip, compiler `-Xplugin`,
  releasing config). It cannot be removed the way the develocity plugin was.

This run's completed migration work (committed separately): warnings-as-errors relaxation
for the preview, and removal of the develocity plugin (also preview-incompatible:
`NoSuchMethodError GradleEnterprisePluginConfig.getDevelocityUrl()`).
