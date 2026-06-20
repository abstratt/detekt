# Migration Notes

Residual scanner hits judged after review. All entries below are confirmed false positives; no rewrite is needed.

## False positives: `SourceTask.getSource()` overrides misattributed to `MinimalJavadocOptions.source`

The scanner flagged `override fun getSource(): FileTree = super.getSource()` as a Cat-B getter for
`org.gradle.external.javadoc.MinimalJavadocOptions.source` (a `scalar`). That attribution is wrong:
in both files the enclosing class extends `org.gradle.api.tasks.SourceTask`, and this is an override
of `SourceTask.getSource()` (return type `FileTree`), which is **not** a migrated lazy property — it
is unrelated to the Javadoc options' `source` field the scanner matched by name. The line is also a
method *declaration* (an `@InputFiles`-annotated override), not a property call site, so there is
nothing to rewrite. Left unchanged.

- `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt` line 212 — `SourceTask.getSource()` override, not `MinimalJavadocOptions.source`.
- `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/DetektCreateBaselineTask.kt` line 185 — `SourceTask.getSource()` override, not `MinimalJavadocOptions.source`.
