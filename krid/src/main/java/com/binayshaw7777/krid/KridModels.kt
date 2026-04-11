package com.binayshaw7777.krid

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

/**
 * A single dated activity value rendered as one grid cell.
 *
 * Example:
 * ```kotlin
 * KridEntry(
 *     date = LocalDate.of(2026, 4, 11),
 *     level = 3,
 *     valueLabel = "12 contributions"
 * )
 * ```
 *
 * @property date the calendar day represented by the cell
 * @property level a zero-or-positive intensity bucket used to pick a color from [KridPalette.levelColors]
 * @property valueLabel optional human-readable metadata for future tooltips, legends, or accessibility text
 */
@Immutable
data class KridEntry(
    val date: LocalDate,
    val level: Int,
    val valueLabel: String? = null
)

/**
 * The color mapping used by Krid when rendering empty, active, and bordered cells.
 *
 * `level` values greater than zero are mapped into [levelColors]. Values beyond the list size
 * are clamped to the last color.
 *
 * Example:
 * ```kotlin
 * val palette = KridPalette(
 *     emptyColor = Color(0xFF1B2430),
 *     levelColors = listOf(
 *         Color(0xFF22543D),
 *         Color(0xFF2F855A),
 *         Color(0xFF48BB78),
 *         Color(0xFF9AE6B4)
 *     ),
 *     borderColor = Color(0xFF223344)
 * )
 * ```
 */
@Immutable
data class KridPalette(
    val emptyColor: Color,
    val levelColors: List<Color>,
    val borderColor: Color = Color.Transparent
) {
    /**
     * Resolves the visual color for a cell based on its intensity and whether the date belongs to
     * the requested range.
     */
    fun colorFor(level: Int, inRange: Boolean, outOfRangeAlpha: Float): Color {
        if (!inRange) {
            return emptyColor.copy(alpha = outOfRangeAlpha)
        }
        if (level <= 0 || levelColors.isEmpty()) {
            return emptyColor
        }
        val index = (level - 1).coerceIn(0, levelColors.lastIndex)
        return levelColors[index]
    }
}

/**
 * Visual sizing and spacing options for the grid itself.
 *
 * [preferredCellSize] is the user-intended size. Krid constrains it within [minCellSize] and
 * [maxCellSize] so the rendered grid stays internally consistent.
 *
 * Example:
 * ```kotlin
 * val gridStyle = KridGridStyle(
 *     preferredCellSize = 14.dp,
 *     cellSpacing = 3.dp,
 *     cornerRadius = 4.dp,
 *     borderWidth = 1.dp
 * )
 * ```
 */
@Immutable
data class KridGridStyle(
    val preferredCellSize: Dp = 16.dp,
    val minCellSize: Dp = 8.dp,
    val maxCellSize: Dp = 28.dp,
    val cellSpacing: Dp = 4.dp,
    val cornerRadius: Dp = 4.dp,
    val borderWidth: Dp = 0.dp,
    val contentPadding: Dp = 0.dp,
    val outOfRangeAlpha: Float = 0.28f
)

/**
 * Controls axis labels around the grid, including month headers and weekday labels.
 *
 * Example:
 * ```kotlin
 * val axisStyle = KridAxisStyle(
 *     showMonthLabels = true,
 *     showWeekdayLabels = true,
 *     weekdayLabelWidth = 36.dp
 * )
 * ```
 */
data class KridAxisStyle(
    val showMonthLabels: Boolean = true,
    val showWeekdayLabels: Boolean = true,
    val weekdayLabelWidth: Dp = 34.dp,
    val monthLabelHeight: Dp = 22.dp,
    val labelTextStyle: TextStyle = TextStyle.Default,
    val monthLabelFormatter: (LocalDate) -> String = { date ->
        date.month.getDisplayName(JavaTextStyle.SHORT, Locale.getDefault()).uppercase(Locale.getDefault())
    },
    val weekdayLabelFormatter: (DayOfWeek) -> String = { dayOfWeek ->
        dayOfWeek.getDisplayName(JavaTextStyle.SHORT, Locale.getDefault()).take(3)
    }
)

/**
 * Controls the optional legend shown below a grid.
 *
 * Example:
 * ```kotlin
 * val legendStyle = KridLegendStyle(showLegend = true)
 * ```
 */
@Immutable
data class KridLegendStyle(
    val showLegend: Boolean = true,
    val labelTextStyle: TextStyle = TextStyle.Default
)

/**
 * Metadata used by [KridCard] to render a card header around a grid.
 *
 * Example:
 * ```kotlin
 * val meta = KridCardMeta(
 *     title = "Meditation",
 *     subtitle = "Daily focus ritual",
 *     trailingValue = "20",
 *     trailingIcon = "🔥"
 * )
 * ```
 */
@Immutable
data class KridCardMeta(
    val title: String,
    val subtitle: String? = null,
    val trailingValue: String? = null,
    val trailingIcon: String? = null
)

/**
 * The complete dataset required to render a Krid graph.
 *
 * Krid aligns the provided [startDate] and [endDate] to full weeks internally so the grid remains
 * rectangular, while dates outside the requested range are rendered with reduced emphasis.
 *
 * Example:
 * ```kotlin
 * val data = KridGridData(
 *     entries = listOf(
 *         KridEntry(LocalDate.of(2026, 4, 10), 1),
 *         KridEntry(LocalDate.of(2026, 4, 11), 3),
 *         KridEntry(LocalDate.of(2026, 4, 12), 4)
 *     ),
 *     startDate = LocalDate.of(2026, 4, 1),
 *     endDate = LocalDate.of(2026, 4, 30),
 *     firstDayOfWeek = DayOfWeek.SUNDAY
 * )
 * ```
 */
@Immutable
data class KridGridData(
    val entries: List<KridEntry>,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY
)

@Immutable
internal data class KridResolvedCell(
    val date: LocalDate,
    val level: Int,
    val inRange: Boolean,
    val valueLabel: String?
)

@Immutable
internal data class KridMonthAnchor(
    val date: LocalDate,
    val columnIndex: Int
)

@Immutable
internal data class KridResolvedGrid(
    val columns: List<List<KridResolvedCell>>,
    val monthAnchors: List<KridMonthAnchor>,
    val weekdays: List<DayOfWeek>
)
