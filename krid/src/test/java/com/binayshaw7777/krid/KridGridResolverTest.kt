package com.binayshaw7777.krid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class KridGridResolverTest {
    @Test
    fun `resolveGrid aligns range into full week columns`() {
        val start = LocalDate.of(2026, 6, 3)
        val end = LocalDate.of(2026, 6, 17)

        val grid = resolveGrid(
            KridGridData(
                entries = listOf(
                    KridEntry(date = start, level = 2),
                    KridEntry(date = end, level = 4)
                ),
                startDate = start,
                endDate = end,
                firstDayOfWeek = DayOfWeek.MONDAY
            )
        )

        assertEquals(3, grid.columns.size)
        assertEquals(LocalDate.of(2026, 6, 1), grid.columns.first().first().date)
        assertEquals(LocalDate.of(2026, 6, 21), grid.columns.last().last().date)
        assertTrue(grid.monthAnchors.isNotEmpty())
    }
}
