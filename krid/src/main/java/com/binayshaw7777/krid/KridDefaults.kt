package com.binayshaw7777.krid

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Default Material-aware styling helpers for Krid components.
 *
 * These defaults are composable because they derive colors and typography from the current
 * [MaterialTheme].
 *
 * Example:
 * ```kotlin
 * val palette = KridDefaults.palette()
 * val gridStyle = KridDefaults.gridStyle()
 * val axisStyle = KridDefaults.axisStyle()
 * val legendStyle = KridDefaults.legendStyle()
 * ```
 */
object KridDefaults {
    /**
     * Returns a default palette using the current Material color scheme.
     */
    @Composable
    fun palette(): KridPalette = KridPalette(
        emptyColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        levelColors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.40f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.58f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
            MaterialTheme.colorScheme.primary
        ),
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    )

    /**
     * Returns the default grid sizing configuration.
     */
    @Composable
    fun gridStyle(): KridGridStyle = KridGridStyle()

    /**
     * Returns the default axis label styling.
     */
    @Composable
    fun axisStyle(): KridAxisStyle = KridAxisStyle(
        labelTextStyle = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    )

    /**
     * Returns the default legend styling.
     */
    @Composable
    fun legendStyle(): KridLegendStyle = KridLegendStyle(
        labelTextStyle = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    )
}
