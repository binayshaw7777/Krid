# Krid v0.1.0

First public release of `Krid`, a Jetpack Compose library for activity grids, heatmaps, streak boards, and date-based trackers.

## Highlights

- Added `KridGrid` for rendering date-based activity grids in Compose.
- Added `KridCard` for a higher-level card wrapper with metadata and legend support.
- Added customizable styling for palette, cell sizing, spacing, corner radius, borders, labels, and legend display.
- Added support for month labels, weekday labels, and custom label formatters.
- Added stable core models including `KridGridData`, `KridEntry`, `KridPalette`, `KridGridStyle`, `KridAxisStyle`, `KridLegendStyle`, and `KridCardMeta`.
- Added sample playground coverage in the app module to validate presets and configuration behavior.
- Added unit tests for initial grid-resolution logic.
- Added JitPack-ready publishing configuration for the `:krid` module.

## Dependency

```kotlin
repositories {
    google()
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.binayshaw7777:Krid:v0.1.0")
}
```

## Notes

- This is the initial public API and may still evolve in upcoming releases.
- JitPack is the first distribution path for Krid.
