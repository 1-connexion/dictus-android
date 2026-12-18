package dev.pivisolutions.dictus.ime.ui

import dev.pivisolutions.dictus.ime.model.KeyboardLayouts
import org.junit.Assert.assertEquals
import org.junit.Test

/** The letter rows sit on Gboard's grid: every row has the same 10 columns. */
class KeyRowGridTest {
    // A Pixel-sized phone: 393 dp wide, 4.4 dp edge, 5 dp gap, so 10 keys of 33.8 dp.
    private val edge = 4f
    private val gap = 5f
    private val width = 393f

    /** The x of each item's left edge in a row laid out as KeyRow does, in dp. */
    private fun lefts(multipliers: List<Float>): List<Float> {
        val weights = multipliers.map(::gridSlotWeight)
        val free = width - 2 * edge - gap * (multipliers.size - 1)
        var x = edge
        return multipliers.indices.map { i ->
            val left = x
            x += free * weights[i] / weights.sum() + gap
            left
        }
    }

    @Test
    fun `the home row key after the half spacer starts half a pitch in`() {
        val row1 = KeyboardLayouts.qwertyLetters[0].map { it.widthMultiplier }
        val row2 = KeyboardLayouts.qwertyLetters[1].map { it.widthMultiplier }
        val keyWidth = (width - 2 * edge - 9 * gap) / 10
        val expectedA = edge + 0.5f * (keyWidth + gap)
        assertEquals(expectedA, lefts(row2)[1], 0.6f)
        // and the key above it, w, is half a pitch to the left of the second key's start
        assertEquals(edge, lefts(row1)[0], 0.001f)
    }

    @Test
    fun `the first and last keys of every full row reach the same edges`() {
        KeyboardLayouts.qwertyLetters.forEach { row ->
            val m = row.map { it.widthMultiplier }
            val weights = m.map(::gridSlotWeight)
            val free = width - 2 * edge - gap * (m.size - 1)
            val last = lefts(m).last() + free * weights.last() / weights.sum()
            assertEquals(width - edge, last, 0.01f)
        }
    }
}
