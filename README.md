# Krid

<p align="left">
  <img src="https://img.shields.io/badge/Android-24%2B-34A853?logo=android&logoColor=white" alt="Android API 24+">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.03.00-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-enabled-1E88E5?logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/Library-Android%20AAR-0F9D58" alt="Android AAR">
</p>

Krid is a Jetpack Compose library for activity grids, heatmaps, streak boards, and dense date-based trackers.

## Features

- Date-based activity grids and heatmaps
- Month and weekday labels
- Custom month and weekday formatters
- Legend rendering
- Card-style wrapper UI
- Compose-first customization for spacing, size, radius, and palette

## Install

```kotlin
repositories {
    google()
    mavenCentral()
    maven("https://jitpack.io")
}
```

```kotlin
dependencies {
    implementation("com.github.binayshaw7777.Krid:krid:v0.1.0")
}
```

## Basic Usage

```kotlin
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

## Customized Card

```kotlin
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

## Main Types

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
