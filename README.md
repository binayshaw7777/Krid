# Krid

<p align="left">
  <img src="https://img.shields.io/badge/Android-24%2B-34A853?logo=android&logoColor=white" alt="Android API 24+">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.03.00-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-enabled-1E88E5?logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/Library-Android%20AAR-0F9D58" alt="Android AAR">
</p>

Krid is a Jetpack Compose library for activity grids, heatmaps, streak boards, and dense date-based trackers.

It takes the visual language people know from GitHub contribution graphs, LeetCode calendars, and habit-tracker blocks, then pushes it toward a more reusable Compose API: customizable cell sizing, custom labels, card wrappers, legends, palette control, and a sample playground for rapid iteration.

Suggested repository description:
`Flexible Jetpack Compose activity grid / heatmap library for Android.`

## Why This Exists

Most activity-graph UIs start simple and get messy fast:

- labels stop lining up once the grid scrolls
- month boundaries get weird when weeks overlap
- cell sizes collapse under width pressure
- one design works for GitHub-style graphs but not for habit cards
- sample code is too static to validate API design

Krid is being built to solve those problems in a reusable Android-first library, not as a one-off screen.

## Current Shape

The repo currently contains two modules:

- `:krid`
  The reusable Compose library module
- `:app`
  A sample playground app used to test presets, layout tuning, label behavior, and styling controls

The library already supports:

- date-based grid rendering
- month and weekday labels
- custom month and weekday formatters
- legend rendering
- card-style wrapper UI
- previews for library components and sample playground variants
- KDoc on the public API with usage snippets

## Tech Stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose |
| Design system | Material 3 |
| Build | Gradle Kotlin DSL |
| Packaging target | Android AAR |
| Example app | Android sample module |

## Design Goals

Krid is opinionated in a few places:

- Uniform cells win over decorative layout tricks.
- Scroll is better than distortion when the user explicitly asks for larger cells.
- Label formatting should be part of the library API, not hidden in sample code.
- Public API should stay small enough to trust and flexible enough to extend.
- Library dependencies should stay minimal and intentional.

## Lightweight Strategy

This is the part that matters long term.

### 1. Keep the runtime dependency surface tiny

The library currently depends on:

- `androidx.core:core-ktx`
- Compose UI / Foundation / Graphics / Material 3

That is a good starting point for a UI library. Avoid adding:

- image loaders
- logging frameworks in the library runtime
- DI frameworks
- reflection-heavy helpers
- analytics SDKs
- color-picker libraries unless they are sample-app only

If a dependency is only useful for demos, previews, publishing, benchmarking, or internal QA, keep it out of `:krid` and put it in `:app`, build logic, or CI.

### 2. Prefer stable, immutable UI models

Compose performance is strongly affected by stability. Android’s Compose guidance explicitly notes that collection types such as `List`, `Set`, and `Map` are treated as unstable, and recommends immutable models or immutable collections when this becomes a bottleneck.

For Krid this means:

- keep public models small and immutable
- avoid mutable properties in render models
- avoid shoving app state into the rendering API
- consider `kotlinx.collections.immutable` later if recomposition profiling justifies it

Do not add it yet unless measurement says it is worth it.

### 3. Do less work in composition

Compose best-practice guidance is clear: expensive calculations should be cached with `remember`, and rapidly changing state should be narrowed with `derivedStateOf` when appropriate.

For Krid that means:

- keep date bucketing and anchor generation deterministic
- cache derived grid structures
- avoid reading fast-changing state higher than necessary
- avoid state writes during composition

### 4. Separate library behavior from playground behavior

The sample app is allowed to be expressive.
The library should stay boring in the best possible way.

That means:

- no sample-only themes in the public API
- no demo-specific text in library defaults
- no preview helpers leaking into runtime API

### 5. Treat binary compatibility as a product responsibility

Once Krid is published, API changes stop being local refactors. Kotlin’s current guidance recommends binary compatibility validation for libraries, and Kotlin Gradle now supports ABI validation directly.

This should be added before the first real public release.

### 6. Optimize for maintainability before micro-optimization

The first goal is a library that is easy to reason about and hard to break.
After that, add performance tooling:

- ABI validation
- benchmark module if needed
- screenshot / preview validation later
- release checks in CI

## Getting Started

### Clone and run the sample app

```bash
git clone <your-repo-url>
cd Krid
./gradlew :app:installDebug
```

On Windows:

```powershell
.\gradlew.bat :app:installDebug
```

### Open in Android Studio

1. Open the project root.
2. Sync Gradle.
3. Run the `app` configuration.
4. Explore the playground screen to validate cell size, spacing, labels, and palette behavior.

## Local Usage

Until this library is published, consume it as a local module:

```kotlin
// settings.gradle.kts
include(":krid")
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":krid"))
}
```

## Basic Example

```kotlin
import com.binayshaw7777.krid.KridDefaults
import com.binayshaw7777.krid.KridEntry
import com.binayshaw7777.krid.KridGrid
import com.binayshaw7777.krid.KridGridData
import java.time.LocalDate

val data = KridGridData(
    entries = listOf(
        KridEntry(LocalDate.of(2026, 4, 1), 1),
        KridEntry(LocalDate.of(2026, 4, 2), 2),
        KridEntry(LocalDate.of(2026, 4, 3), 4)
    ),
    startDate = LocalDate.of(2026, 4, 1),
    endDate = LocalDate.of(2026, 4, 30)
)

KridGrid(
    data = data,
    palette = KridDefaults.palette(),
    gridStyle = KridDefaults.gridStyle(),
    axisStyle = KridDefaults.axisStyle(),
    legendStyle = KridDefaults.legendStyle()
)
```

## Flexible Example

```kotlin
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.binayshaw7777.krid.KridAxisStyle
import com.binayshaw7777.krid.KridCard
import com.binayshaw7777.krid.KridCardMeta
import com.binayshaw7777.krid.KridEntry
import com.binayshaw7777.krid.KridGridData
import com.binayshaw7777.krid.KridGridStyle
import com.binayshaw7777.krid.KridLegendStyle
import com.binayshaw7777.krid.KridPalette
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun ReadingTrackerCard() {
    val data = KridGridData(
        entries = buildList {
            val start = LocalDate.of(2026, 1, 1)
            repeat(120) { offset ->
                val date = start.plusDays(offset.toLong())
                val level = when {
                    date.dayOfWeek == DayOfWeek.SUNDAY -> 0
                    date.dayOfWeek == DayOfWeek.SATURDAY -> 1
                    offset % 9 == 0 -> 4
                    offset % 4 == 0 -> 3
                    else -> 2
                }
                add(KridEntry(date = date, level = level, valueLabel = "$level sessions"))
            }
        },
        startDate = LocalDate.of(2026, 1, 1),
        endDate = LocalDate.of(2026, 4, 30),
        firstDayOfWeek = DayOfWeek.MONDAY
    )

    KridCard(
        data = data,
        meta = KridCardMeta(
            title = "Reading",
            subtitle = "Daily study consistency",
            trailingValue = "47",
            trailingIcon = "days"
        ),
        palette = KridPalette(
            emptyColor = Color(0xFF1C2430),
            levelColors = listOf(
                Color(0xFF315B8A),
                Color(0xFF3977C9),
                Color(0xFF46A4FF),
                Color(0xFF98D0FF)
            ),
            borderColor = Color(0xFF223142)
        ),
        gridStyle = KridGridStyle(
            preferredCellSize = 14.dp,
            minCellSize = 10.dp,
            maxCellSize = 20.dp,
            cellSpacing = 3.dp,
            cornerRadius = 4.dp,
            borderWidth = 1.dp
        ),
        axisStyle = KridAxisStyle(
            showMonthLabels = true,
            showWeekdayLabels = true,
            monthLabelFormatter = { date -> "${date.month.name.take(3)} ${date.year}" },
            weekdayLabelFormatter = { day -> day.name.take(2) },
            labelTextStyle = MaterialTheme.typography.labelSmall
        ),
        legendStyle = KridLegendStyle(
            showLegend = true,
            labelTextStyle = MaterialTheme.typography.labelSmall
        )
    )
}
```

## API Overview

Core public types:

- `KridGrid`
- `KridCard`
- `KridGridData`
- `KridEntry`
- `KridPalette`
- `KridGridStyle`
- `KridAxisStyle`
- `KridLegendStyle`
- `KridCardMeta`
- `KridDefaults`

## Sample App

The sample app exists to validate the API, not to hide implementation gaps.

It currently includes:

- multiple visual presets inspired by contribution graphs and habit boards
- controls for cell size, spacing, corner radius, border width
- toggles for labels, legend, and card chrome
- RGB palette editing
- preview coverage for the library and sample app

## Repository Operations Plan

If this project is meant to live for a long time, these are the tools worth enabling.

### Recommended immediately

- GitHub issue forms for bug reports and feature requests
- Dependabot alerts and version updates
- GitHub traffic insights
- GitHub Projects for roadmap / triage
- `SECURITY.md` for vulnerability reporting

### Recommended before first public release

- ABI validation for `:krid`
- release notes discipline
- versioning policy
- publishing pipeline for Maven Central Central Portal
- at least one CI workflow for build verification

### Recommended once adoption starts

- screenshot regression tests or visual checks
- benchmark coverage if rendering gets heavier
- security advisories for real vulnerability handling
- changelog automation

## Long-Term Monitoring

Here is the practical stack I would use for Krid:

| Concern | Tool | Why it matters |
| --- | --- | --- |
| Dependency security | GitHub Dependabot alerts | catches vulnerable transitive dependencies |
| Dependency freshness | Dependabot version updates | keeps Compose / AGP / Kotlin moving intentionally |
| Traffic | GitHub Insights Traffic | basic visibility into visits, clones, and popular content |
| Bug intake | GitHub issue forms | structured reports reduce back-and-forth |
| Roadmap | GitHub Projects | keeps bugs, enhancements, and release work visible |
| Security disclosure | GitHub security advisories + `SECURITY.md` | gives a private path for vulnerability reports |
| API stability | Kotlin ABI validation | prevents accidental binary breaks after publishing |
| Package visibility later | Sonatype Central Portal + Publisher Insights | release pipeline + downstream package visibility |

## Publishing Direction

Krid is being prepared for Maven Central through Sonatype Central Portal.

The publishing infrastructure can be wired before the project is public, but the final release metadata still depends on:

- the real public repository URL
- your chosen `groupId`
- your actual license choice
- signing configuration

Until those are finalized, the repo should be treated as publish-ready scaffolding rather than a release-ready artifact.

## Contributing

This project is still forming its public API, so contributions should stay disciplined.

Before opening a PR:

1. Read `AGENTS.md`
2. Read `.agents/Rules.md`
3. Check `.agents/Plan.md`
4. Keep library changes and sample-app changes clearly separated

## Repository Files Worth Reading

- [`AGENTS.md`](AGENTS.md)
- [`.agents/Rules.md`](.agents/Rules.md)
- [`.agents/Plan.md`](.agents/Plan.md)
- [`.agents/Checklist.md`](.agents/Checklist.md)
- [`SECURITY.md`](SECURITY.md)
- [`docs/LIGHTWEIGHT_STRATEGY.md`](docs/LIGHTWEIGHT_STRATEGY.md)
- [`docs/PUBLISHING_SECRETS.md`](docs/PUBLISHING_SECRETS.md)

## Status

Krid is under active design and not yet published.

That is a good thing right now. It means the API can still be tightened before people depend on it.
