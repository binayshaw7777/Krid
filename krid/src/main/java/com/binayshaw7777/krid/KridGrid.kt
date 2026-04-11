package com.binayshaw7777.krid

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

/**
 * Renders a date-based activity grid similar to GitHub contribution charts or habit heatmaps.
 *
 * The grid keeps every cell square and uniform within a render pass. If the configured cell size
 * exceeds the available width, the heatmap scrolls horizontally instead of silently distorting the
 * layout.
 *
 * Example:
 * ```kotlin
 * val data = KridGridData(
 *     entries = listOf(
 *         KridEntry(LocalDate.of(2026, 4, 1), 1),
 *         KridEntry(LocalDate.of(2026, 4, 2), 2),
 *         KridEntry(LocalDate.of(2026, 4, 3), 4)
 *     ),
 *     startDate = LocalDate.of(2026, 4, 1),
 *     endDate = LocalDate.of(2026, 4, 30)
 * )
 *
 * KridGrid(
 *     data = data,
 *     palette = KridDefaults.palette(),
 *     gridStyle = KridGridStyle(preferredCellSize = 14.dp)
 * )
 * ```
 *
 * @param data the dated activity data and visible date range
 * @param modifier optional container modifier
 * @param palette color mapping for empty and active cells
 * @param gridStyle size, spacing, border, and padding controls
 * @param axisStyle month and weekday label configuration
 * @param legendStyle optional legend configuration
 * @param debugLogging enables lightweight layout logs for development
 */
@Composable
fun KridGrid(
    data: KridGridData,
    modifier: Modifier = Modifier,
    palette: KridPalette = KridDefaults.palette(),
    gridStyle: KridGridStyle = KridDefaults.gridStyle(),
    axisStyle: KridAxisStyle = KridDefaults.axisStyle(),
    legendStyle: KridLegendStyle = KridDefaults.legendStyle(),
    debugLogging: Boolean = false
) {
    val resolved = remember(data) {
        resolveGrid(data = data)
    }
    val listState = rememberLazyListState()
    val columns = max(resolved.columns.size, 1)
    val spacing = gridStyle.cellSpacing
    val cellSize = gridStyle.preferredCellSize
        .coerceIn(gridStyle.minCellSize, gridStyle.maxCellSize)
    val monthLabelSpans = remember(resolved.monthAnchors, columns) {
        resolved.monthAnchors.mapIndexed { index, anchor ->
            KridMonthLabelSpan(
                date = anchor.date,
                columnIndex = anchor.columnIndex,
                spanColumns = (resolved.monthAnchors.getOrNull(index + 1)?.columnIndex ?: columns) - anchor.columnIndex
            )
        }.associateBy { it.columnIndex }
    }

    if (debugLogging) {
        Log.d(
            "KridGrid",
            "columns=$columns cellSize=$cellSize spacing=$spacing lazy=true"
        )
    }

    Column(
        modifier = modifier.padding(gridStyle.contentPadding)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.Top
        ) {
            if (axisStyle.showWeekdayLabels) {
                Column(
                    modifier = Modifier.width(axisStyle.weekdayLabelWidth),
                    verticalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    if (axisStyle.showMonthLabels) {
                        Spacer(modifier = Modifier.height(axisStyle.monthLabelHeight))
                    }
                    resolved.weekdays.forEach { dayOfWeek ->
                        Box(
                            modifier = Modifier.height(cellSize),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = axisStyle.weekdayLabelFormatter(dayOfWeek),
                                style = axisStyle.labelTextStyle,
                                autoSize = TextAutoSize.StepBased(
                                    minFontSize = 8.sp,
                                    maxFontSize = 11.sp,
                                    stepSize = 0.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }
                    }
                }
            }

            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                itemsIndexed(
                    items = resolved.columns,
                    key = { _, column -> column.first().date.toEpochDay() },
                    contentType = { _, _ -> "week-column" }
                ) { index, column ->
                    val monthSpan = monthLabelSpans[index]
                    KridWeekColumn(
                        column = column,
                        monthSpan = monthSpan,
                        cellSize = cellSize,
                        spacing = spacing,
                        palette = palette,
                        gridStyle = gridStyle,
                        axisStyle = axisStyle
                    )
                }
            }
        }

        if (legendStyle.showLegend) {
            Spacer(modifier = Modifier.height(12.dp))
            KridLegend(
                palette = palette,
                legendStyle = legendStyle,
                gridStyle = gridStyle
            )
        }
    }
}

/**
 * Wraps [KridGrid] in a Material card with a simple title and summary header.
 *
 * Use this when the graph should be presented as a self-contained dashboard block.
 *
 * Example:
 * ```kotlin
 * KridCard(
 *     data = data,
 *     meta = KridCardMeta(
 *         title = "Open Source",
 *         subtitle = "Monthly contributions",
 *         trailingValue = "84",
 *         trailingIcon = "🔥"
 *     )
 * )
 * ```
 */
@Composable
fun KridCard(
    data: KridGridData,
    modifier: Modifier = Modifier,
    meta: KridCardMeta,
    palette: KridPalette = KridDefaults.palette(),
    gridStyle: KridGridStyle = KridDefaults.gridStyle(),
    axisStyle: KridAxisStyle = KridDefaults.axisStyle(),
    legendStyle: KridLegendStyle = KridDefaults.legendStyle(),
    debugLogging: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meta.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    meta.subtitle?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val trailingText = listOfNotNull(meta.trailingValue, meta.trailingIcon).joinToString(" ")
                if (trailingText.isNotBlank()) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            KridGrid(
                data = data,
                palette = palette,
                gridStyle = gridStyle,
                axisStyle = axisStyle,
                legendStyle = legendStyle,
                debugLogging = debugLogging
            )
        }
    }
}

@Composable
private fun KridLegend(
    palette: KridPalette,
    legendStyle: KridLegendStyle,
    gridStyle: KridGridStyle
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Less", style = legendStyle.labelTextStyle)
        listOf(0).plus(palette.levelColors.indices.map { it + 1 }).forEach { level ->
            val color = palette.colorFor(
                level = level,
                inRange = true,
                outOfRangeAlpha = gridStyle.outOfRangeAlpha
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
                    .then(
                        if (gridStyle.borderWidth > 0.dp) {
                            Modifier.border(
                                width = gridStyle.borderWidth,
                                color = palette.borderColor,
                                shape = RoundedCornerShape(4.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
        Text("More", style = legendStyle.labelTextStyle)
    }
}

@Composable
private fun KridCell(
    cell: KridResolvedCell,
    cellSize: Dp,
    palette: KridPalette,
    gridStyle: KridGridStyle
) {
    val shape = RoundedCornerShape(gridStyle.cornerRadius)
    Box(
        modifier = Modifier
            .size(cellSize)
            .clip(shape)
            .background(
                color = palette.colorFor(
                    level = cell.level,
                    inRange = cell.inRange,
                    outOfRangeAlpha = gridStyle.outOfRangeAlpha
                )
            )
            .then(
                if (gridStyle.borderWidth > 0.dp) {
                    Modifier.border(
                        width = gridStyle.borderWidth,
                        color = palette.borderColor,
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
    )
}

@Composable
private fun KridWeekColumn(
    column: List<KridResolvedCell>,
    monthSpan: KridMonthLabelSpan?,
    cellSize: Dp,
    spacing: Dp,
    palette: KridPalette,
    gridStyle: KridGridStyle,
    axisStyle: KridAxisStyle
) {
    Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
        if (axisStyle.showMonthLabels) {
            Box(
                modifier = Modifier
                    .width(cellSize)
                    .height(axisStyle.monthLabelHeight)
            ) {
                monthSpan?.let {
                    val labelWidth = (cellSize * it.spanColumns) + (spacing * (it.spanColumns - 1).coerceAtLeast(0))
                    Text(
                        text = axisStyle.monthLabelFormatter(it.date),
                        style = axisStyle.labelTextStyle,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 8.sp,
                            maxFontSize = 12.sp,
                            stepSize = 0.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(labelWidth)
                    )
                }
            }
        }

        column.forEach { cell ->
            KridCell(
                cell = cell,
                cellSize = cellSize,
                palette = palette,
                gridStyle = gridStyle
            )
        }
    }
}

internal fun resolveGrid(data: KridGridData): KridResolvedGrid {
    require(!data.endDate.isBefore(data.startDate)) {
        "endDate must be on or after startDate"
    }

    val entriesByDate = data.entries
        .sortedBy { it.date }
        .associateBy { it.date }

    val alignedStart = alignStart(data.startDate, data.firstDayOfWeek)
    val alignedEnd = alignEnd(data.endDate, data.firstDayOfWeek)
    val totalDays = ChronoUnit.DAYS.between(alignedStart, alignedEnd).toInt() + 1

    val columns = mutableListOf<List<KridResolvedCell>>()
    var cursor = alignedStart
    repeat(totalDays / 7) {
        val week = buildList {
            repeat(7) {
                val entry = entriesByDate[cursor]
                add(
                    KridResolvedCell(
                        date = cursor,
                        level = entry?.level?.coerceAtLeast(0) ?: 0,
                        inRange = !cursor.isBefore(data.startDate) && !cursor.isAfter(data.endDate),
                        valueLabel = entry?.valueLabel
                    )
                )
                cursor = cursor.plusDays(1)
            }
        }
        columns += week
    }

    val monthAnchors = buildList {
        var lastMonthKey: Pair<Int, Int>? = null
        columns.forEachIndexed { columnIndex, column ->
            val firstVisibleDate = column
                .firstOrNull { it.inRange }
                ?.date
                ?: return@forEachIndexed

            val monthKey = firstVisibleDate.year to firstVisibleDate.monthValue
            if (monthKey != lastMonthKey) {
                add(
                    KridMonthAnchor(
                        date = firstVisibleDate,
                        columnIndex = columnIndex
                    )
                )
                lastMonthKey = monthKey
            }
        }
    }

    return KridResolvedGrid(
        columns = columns,
        monthAnchors = monthAnchors,
        weekdays = weekdaySequence(firstDayOfWeek = data.firstDayOfWeek)
    )
}

private fun alignStart(date: LocalDate, firstDayOfWeek: DayOfWeek): LocalDate {
    var current = date
    while (current.dayOfWeek != firstDayOfWeek) {
        current = current.minusDays(1)
    }
    return current
}

private fun alignEnd(date: LocalDate, firstDayOfWeek: DayOfWeek): LocalDate {
    val lastDayOfWeek = weekdaySequence(firstDayOfWeek).last()
    var current = date
    while (current.dayOfWeek != lastDayOfWeek) {
        current = current.plusDays(1)
    }
    return current
}

private fun weekdaySequence(firstDayOfWeek: DayOfWeek): List<DayOfWeek> =
    List(7) { offset ->
        DayOfWeek.of(((firstDayOfWeek.value - 1 + offset) % 7) + 1)
    }

private fun previewData(
    startDate: LocalDate = LocalDate.of(2026, 1, 1),
    weeks: Int = 18,
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY
): KridGridData {
    val endDate = startDate.plusWeeks(weeks.toLong()).minusDays(1)
    val totalDays = ChronoUnit.DAYS.between(startDate, endDate).toInt()
    val entries = buildList {
        repeat(totalDays + 1) { offset ->
            val date = startDate.plusDays(offset.toLong())
            val level = when {
                date.dayOfWeek == DayOfWeek.SATURDAY -> 0
                (offset / 7 + date.dayOfWeek.value) % 5 == 0 -> 4
                date.dayOfWeek == DayOfWeek.MONDAY || date.dayOfWeek == DayOfWeek.THURSDAY -> 3
                else -> 2
            }
            add(KridEntry(date = date, level = level))
        }
    }

    return KridGridData(
        entries = entries,
        startDate = startDate,
        endDate = endDate,
        firstDayOfWeek = firstDayOfWeek
    )
}

@Preview(name = "Krid Grid", showBackground = true, backgroundColor = 0xFF081018, widthDp = 420)
@Composable
private fun KridGridPreview() {
    MaterialTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(16.dp)
        ) {
            KridGrid(
                data = previewData(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Krid Grid Compact", showBackground = true, backgroundColor = 0xFF081018, widthDp = 320)
@Composable
private fun KridGridCompactPreview() {
    MaterialTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(16.dp)
        ) {
            KridGrid(
                data = previewData(firstDayOfWeek = DayOfWeek.MONDAY),
                gridStyle = KridGridStyle(
                    preferredCellSize = 12.dp,
                    minCellSize = 8.dp,
                    maxCellSize = 18.dp,
                    cellSpacing = 3.dp,
                    cornerRadius = 3.dp,
                    borderWidth = 1.dp
                ),
                axisStyle = KridAxisStyle(
                    showMonthLabels = true,
                    showWeekdayLabels = false,
                    labelTextStyle = MaterialTheme.typography.labelSmall
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Krid Card", showBackground = true, backgroundColor = 0xFF081018, widthDp = 420)
@Composable
private fun KridCardPreview() {
    MaterialTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(16.dp)
        ) {
            KridCard(
                data = previewData(),
                meta = KridCardMeta(
                    title = "Meditation",
                    subtitle = "Daily focus ritual",
                    trailingValue = "20",
                    trailingIcon = "*"
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class KridMonthLabelSpan(
    val date: LocalDate,
    val columnIndex: Int,
    val spanColumns: Int
)
