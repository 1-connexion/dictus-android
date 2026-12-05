package dev.pivisolutions.dictus.ime.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** The letter rows sit on Gboard's grid: every row has the same 10 columns. */
class KeyRowGridTest {
    private val unit = 33.8.dp
    private val gap = 5.dp

    @Test
    fun `a spacer of half a unit shifts the next key by half a pitch`() {
        val spacer = gridSlotWidth(unit, gap, 0.5f)
        // The key after the spacer starts after the spacer and one gap.
        assertEquals(0.5f * (unit.value + gap.value), spacer.value + gap.value, 0.001f)
    }

    @Test
    fun `a 1_5 key covers one and a half columns including the gap`() {
        assertEquals(1.5f * unit.value + 0.5f * gap.value, gridSlotWidth(unit, gap, 1.5f).value, 0.001f)
    }

    @Test
    fun `every full row is as wide as ten keys and nine gaps`() {
        val rows = listOf(
            KeyboardLayoutsForTest.qwerty[0], KeyboardLayoutsForTest.qwerty[1],
            KeyboardLayoutsForTest.qwerty[2], KeyboardLayoutsForTest.qwerty[3],
        )
        rows.forEach { multipliers ->
            val width = multipliers.sumOf { gridSlotWidth(unit, gap, it).value.toDouble() } +
                (multipliers.size - 1) * gap.value
            assertEquals(10 * unit.value + 9 * gap.value, width.toFloat(), 0.01f)
        }
    }
}

private object KeyboardLayoutsForTest {
    val qwerty: List<List<Float>> = dev.pivisolutions.dictus.ime.model.KeyboardLayouts.qwertyLetters
        .map { row -> row.map { it.widthMultiplier } }
}
