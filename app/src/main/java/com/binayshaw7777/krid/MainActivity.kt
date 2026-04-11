package com.binayshaw7777.krid.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.binayshaw7777.krid.KridAxisStyle
import com.binayshaw7777.krid.KridCard
import com.binayshaw7777.krid.KridCardMeta
import com.binayshaw7777.krid.KridEntry
import com.binayshaw7777.krid.KridGrid
import com.binayshaw7777.krid.KridGridData
import com.binayshaw7777.krid.KridGridStyle
import com.binayshaw7777.krid.KridLegendStyle
import com.binayshaw7777.krid.KridPalette
import com.binayshaw7777.krid.sample.ui.theme.KridTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KridTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KridPlaygroundScreen()
                }
            }
        }
    }
}

private enum class PlaygroundPreset(
    val title: String,
    val subtitle: String,
    val trailingValue: String,
    val trailingIcon: String,
    val defaultFirstDayOfWeek: DayOfWeek
) {
    GITHUB(
        title = "Open Source",
        subtitle = "GitHub-like monthly contribution graph",
        trailingValue = "84",
        trailingIcon = "🔥",
        defaultFirstDayOfWeek = DayOfWeek.SUNDAY
    ),
    LEETCODE(
        title = "Problem Solving",
        subtitle = "Weekday-heavy coding practice rhythm",
        trailingValue = "21",
        trailingIcon = "⚡",
        defaultFirstDayOfWeek = DayOfWeek.SUNDAY
    ),
    HYDRATION(
        title = "Drink Water",
        subtitle = "Dense habit blocks with softer intensity changes",
        trailingValue = "18",
        trailingIcon = "💧",
        defaultFirstDayOfWeek = DayOfWeek.MONDAY
    ),
    MEDITATION(
        title = "Meditation",
        subtitle = "Card-style tracker for a daily ritual",
        trailingValue = "20",
        trailingIcon = "🔥",
        defaultFirstDayOfWeek = DayOfWeek.MONDAY
    )
}

@Composable
private fun KridPlaygroundScreen(
    initialPreset: PlaygroundPreset = PlaygroundPreset.GITHUB,
    initialShowCard: Boolean = true,
    initialShowMonthLabels: Boolean = true,
    initialShowWeekdayLabels: Boolean = true,
    initialShowLegend: Boolean = true
) {
    val scrollState = rememberScrollState()
    val presets = PlaygroundPreset.entries
    var selectedPreset by remember { mutableStateOf(initialPreset) }

    var preferredCellSize by remember { mutableFloatStateOf(16f) }
    var cellSpacing by remember { mutableFloatStateOf(4f) }
    var cornerRadius by remember { mutableFloatStateOf(4f) }
    var borderWidth by remember { mutableFloatStateOf(0f) }
    var showMonthLabels by remember { mutableStateOf(initialShowMonthLabels) }
    var showWeekdayLabels by remember { mutableStateOf(initialShowWeekdayLabels) }
    var showLegend by remember { mutableStateOf(initialShowLegend) }
    var showCard by remember { mutableStateOf(initialShowCard) }
    var firstDayOfWeek by remember { mutableStateOf(selectedPreset.defaultFirstDayOfWeek) }

    var emptyColor by remember { mutableStateOf(Color(0xFF1A2432)) }
    var levelColors by remember {
        mutableStateOf(
            listOf(
                Color(0xFF1F8E4D),
                Color(0xFF2FBF5E),
                Color(0xFF6BE676),
                Color(0xFFB9FF8B)
            )
        )
    }
    var borderColor by remember { mutableStateOf(Color(0xFF223348)) }
    var selectedColorSlot by remember { mutableIntStateOf(0) }

    val startDate = remember(firstDayOfWeek) { LocalDate.now().minusWeeks(19).with(firstDayOfWeek) }
    val endDate = remember { LocalDate.now() }

    val data = remember(selectedPreset, firstDayOfWeek) {
        KridGridData(
            entries = sampleEntries(selectedPreset, startDate, endDate),
            startDate = startDate,
            endDate = endDate,
            firstDayOfWeek = firstDayOfWeek
        )
    }

    val palette = remember(emptyColor, levelColors, borderColor) {
        KridPalette(
            emptyColor = emptyColor,
            levelColors = levelColors,
            borderColor = borderColor
        )
    }

    val gridStyle = KridGridStyle(
        preferredCellSize = preferredCellSize.dp,
        minCellSize = 8.dp,
        maxCellSize = 28.dp,
        cellSpacing = cellSpacing.dp,
        cornerRadius = cornerRadius.dp,
        borderWidth = borderWidth.dp,
        contentPadding = 0.dp
    )

    val axisStyle = KridAxisStyle(
        showMonthLabels = showMonthLabels,
        showWeekdayLabels = showWeekdayLabels,
        labelTextStyle = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )

    val legendStyle = KridLegendStyle(
        showLegend = showLegend,
        labelTextStyle = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Krid Playground",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tune the grid, labels, spacing, and palette directly against live sample data.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Presets",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ChipRow(
                        labels = presets.map { it.name },
                        selectedLabel = selectedPreset.name
                    ) { label ->
                        selectedPreset = presets.first { it.name == label }
                        firstDayOfWeek = selectedPreset.defaultFirstDayOfWeek
                        val presetPalette = paletteFor(selectedPreset)
                        emptyColor = presetPalette.emptyColor
                        levelColors = presetPalette.levelColors
                        borderColor = presetPalette.borderColor
                    }
                }
            }

            if (showCard) {
                KridCard(
                    data = data,
                    meta = KridCardMeta(
                        title = selectedPreset.title,
                        subtitle = selectedPreset.subtitle,
                        trailingValue = selectedPreset.trailingValue,
                        trailingIcon = selectedPreset.trailingIcon
                    ),
                    palette = palette,
                    gridStyle = gridStyle,
                    axisStyle = axisStyle,
                    legendStyle = legendStyle,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KridGrid(
                        data = data,
                        palette = palette,
                        gridStyle = gridStyle.copy(contentPadding = 18.dp),
                        axisStyle = axisStyle,
                        legendStyle = legendStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            ControlCard(title = "Layout") {
                SliderRow(
                    label = "Cell Size",
                    value = preferredCellSize,
                    range = 8f..28f
                ) { preferredCellSize = it }
                SliderRow(
                    label = "Spacing",
                    value = cellSpacing,
                    range = 0f..10f
                ) { cellSpacing = it }
                SliderRow(
                    label = "Corner Radius",
                    value = cornerRadius,
                    range = 0f..10f
                ) { cornerRadius = it }
                SliderRow(
                    label = "Border Width",
                    value = borderWidth,
                    range = 0f..2f
                ) { borderWidth = it }
            }

            ControlCard(title = "Display") {
                ToggleRow("Show Card Chrome", showCard) { showCard = it }
                ToggleRow("Show Month Labels", showMonthLabels) { showMonthLabels = it }
                ToggleRow("Show Weekday Labels", showWeekdayLabels) { showWeekdayLabels = it }
                ToggleRow("Show Legend", showLegend) { showLegend = it }
                ChipRow(
                    labels = listOf("Sun Start", "Mon Start"),
                    selectedLabel = if (firstDayOfWeek == DayOfWeek.SUNDAY) "Sun Start" else "Mon Start"
                ) { label ->
                    firstDayOfWeek = if (label == "Sun Start") DayOfWeek.SUNDAY else DayOfWeek.MONDAY
                }
            }

            ControlCard(title = "Palette") {
                val slotLabels = listOf("Empty", "L1", "L2", "L3", "L4", "Border")
                ChipRow(
                    labels = slotLabels,
                    selectedLabel = slotLabels[selectedColorSlot]
                ) { label ->
                    selectedColorSlot = slotLabels.indexOf(label)
                }

                val selectedColor = when (selectedColorSlot) {
                    0 -> emptyColor
                    1 -> levelColors[0]
                    2 -> levelColors[1]
                    3 -> levelColors[2]
                    4 -> levelColors[3]
                    else -> borderColor
                }

                ColorPreviewRow(color = selectedColor)
                ColorSlider(
                    label = "Red",
                    value = selectedColor.red * 255f
                ) { red ->
                    updateColor(
                        slot = selectedColorSlot,
                        red = red,
                        selectedColor = selectedColor,
                        currentLevels = levelColors,
                        currentEmpty = emptyColor,
                        currentBorder = borderColor
                    ) { newLevels, newEmpty, newBorder ->
                    levelColors = newLevels
                    emptyColor = newEmpty
                    borderColor = newBorder
                    }
                }
                ColorSlider(
                    label = "Green",
                    value = selectedColor.green * 255f
                ) { green ->
                    updateColor(
                        slot = selectedColorSlot,
                        green = green,
                        selectedColor = selectedColor,
                        currentLevels = levelColors,
                        currentEmpty = emptyColor,
                        currentBorder = borderColor
                    ) { newLevels, newEmpty, newBorder ->
                    levelColors = newLevels
                    emptyColor = newEmpty
                    borderColor = newBorder
                    }
                }
                ColorSlider(
                    label = "Blue",
                    value = selectedColor.blue * 255f
                ) { blue ->
                    updateColor(
                        slot = selectedColorSlot,
                        blue = blue,
                        selectedColor = selectedColor,
                        currentLevels = levelColors,
                        currentEmpty = emptyColor,
                        currentBorder = borderColor
                    ) { newLevels, newEmpty, newBorder ->
                    levelColors = newLevels
                    emptyColor = newEmpty
                    borderColor = newBorder
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun ChipRow(
    labels: List<String>,
    selectedLabel: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEach { label ->
            FilterChip(
                selected = label == selectedLabel,
                onClick = { onSelected(label) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label: ${value.formatForUi()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorPreviewRow(color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = color.toHexString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ColorSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label: ${value.roundToInt()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f
        )
    }
}

private fun sampleEntries(
    preset: PlaygroundPreset,
    startDate: LocalDate,
    endDate: LocalDate
): List<KridEntry> {
    val entries = mutableListOf<KridEntry>()
    val totalDays = ChronoUnit.DAYS.between(startDate, endDate).toInt()

    repeat(totalDays + 1) { offset ->
        val date = startDate.plusDays(offset.toLong())
        val week = offset / 7
        val day = date.dayOfWeek

        val level = when (preset) {
            PlaygroundPreset.GITHUB -> {
                if ((week + day.value) % 5 == 0) 4
                else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) 1
                else if (week % 3 == 0) 3
                else 2
            }

            PlaygroundPreset.LEETCODE -> {
                when {
                    day == DayOfWeek.SATURDAY -> 0
                    day == DayOfWeek.SUNDAY -> 1
                    (week + day.value) % 6 == 0 -> 4
                    day == DayOfWeek.WEDNESDAY -> 3
                    else -> 2
                }
            }

            PlaygroundPreset.HYDRATION -> {
                when {
                    day == DayOfWeek.SUNDAY -> 0
                    week % 4 == 0 -> 4
                    day == DayOfWeek.MONDAY || day == DayOfWeek.THURSDAY -> 3
                    else -> 2
                }
            }

            PlaygroundPreset.MEDITATION -> {
                when {
                    (week + day.value) % 7 == 0 -> 4
                    day == DayOfWeek.MONDAY || day == DayOfWeek.TUESDAY -> 3
                    day == DayOfWeek.SATURDAY -> 1
                    else -> 2
                }
            }
        }

        entries += KridEntry(
            date = date,
            level = level
        )
    }

    return entries
}

private fun paletteFor(preset: PlaygroundPreset): KridPalette =
    when (preset) {
        PlaygroundPreset.GITHUB -> KridPalette(
            emptyColor = Color(0xFF192432),
            levelColors = listOf(
                Color(0xFF225C3D),
                Color(0xFF2E8B57),
                Color(0xFF4EC86D),
                Color(0xFF9AF77A)
            ),
            borderColor = Color(0xFF203447)
        )

        PlaygroundPreset.LEETCODE -> KridPalette(
            emptyColor = Color(0xFF1F2130),
            levelColors = listOf(
                Color(0xFF305D96),
                Color(0xFF3480D8),
                Color(0xFF40A1FF),
                Color(0xFF79C6FF)
            ),
            borderColor = Color(0xFF2F3646)
        )

        PlaygroundPreset.HYDRATION -> KridPalette(
            emptyColor = Color(0xFF18202A),
            levelColors = listOf(
                Color(0xFF205C9C),
                Color(0xFF2A83D8),
                Color(0xFF35A8FF),
                Color(0xFF8AD7FF)
            ),
            borderColor = Color(0xFF24303D)
        )

        PlaygroundPreset.MEDITATION -> KridPalette(
            emptyColor = Color(0xFF2A2218),
            levelColors = listOf(
                Color(0xFF80561D),
                Color(0xFFD98A24),
                Color(0xFFFFB13B),
                Color(0xFFFFCF73)
            ),
            borderColor = Color(0xFF4E3A27)
        )
    }

private fun updateColor(
    slot: Int,
    red: Float? = null,
    green: Float? = null,
    blue: Float? = null,
    selectedColor: Color,
    currentLevels: List<Color>,
    currentEmpty: Color,
    currentBorder: Color,
    onUpdated: (List<Color>, Color, Color) -> Unit
) {
    val nextColor = Color(
        red = (red ?: selectedColor.red * 255f) / 255f,
        green = (green ?: selectedColor.green * 255f) / 255f,
        blue = (blue ?: selectedColor.blue * 255f) / 255f,
        alpha = 1f
    )

    when (slot) {
        0 -> onUpdated(currentLevels, nextColor, currentBorder)
        1, 2, 3, 4 -> {
            val nextLevels = currentLevels.toMutableList()
            nextLevels[slot - 1] = nextColor
            onUpdated(nextLevels, currentEmpty, currentBorder)
        }
        else -> onUpdated(currentLevels, currentEmpty, nextColor)
    }
}

private fun Float.formatForUi(): String =
    if (this < 10f) {
        "%.1f".format(this)
    } else {
        roundToInt().toString()
    }

private fun Color.toHexString(): String {
    val red = (this.red * 255).roundToInt().coerceIn(0, 255)
    val green = (this.green * 255).roundToInt().coerceIn(0, 255)
    val blue = (this.blue * 255).roundToInt().coerceIn(0, 255)
    return "#%02X%02X%02X".format(red, green, blue)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun KridPlaygroundPreview() {
    KridTheme {
        KridPlaygroundScreen()
    }
}

@Preview(name = "Playground Raw Grid", showBackground = true, widthDp = 420, heightDp = 1000)
@Composable
private fun KridPlaygroundRawGridPreview() {
    KridTheme {
        KridPlaygroundScreen(
            initialPreset = PlaygroundPreset.LEETCODE,
            initialShowCard = false,
            initialShowMonthLabels = true,
            initialShowWeekdayLabels = true,
            initialShowLegend = true
        )
    }
}

@Preview(name = "Playground Meditation", showBackground = true, widthDp = 420, heightDp = 1000)
@Composable
private fun KridPlaygroundMeditationPreview() {
    KridTheme {
        KridPlaygroundScreen(
            initialPreset = PlaygroundPreset.MEDITATION,
            initialShowCard = true,
            initialShowMonthLabels = false,
            initialShowWeekdayLabels = true,
            initialShowLegend = false
        )
    }
}
