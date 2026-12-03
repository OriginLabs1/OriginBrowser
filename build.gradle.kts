// Origin Browser — top-level build.
// Versions are pinned for reproducible builds; see docs/BUILD.md before changing them.
plugins {
    id("com.android.application") version "9.5.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
