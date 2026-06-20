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
