package dev.pivisolutions.dictus.ime.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutTest {

    @Test
    fun `AZERTY row 1 has correct letters A-Z-E-R-T-Y-U-I-O-P`() {
        val row1 = KeyboardLayouts.azertyLetters[0]
        val labels = row1.map { it.label }
        assertEquals(listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"), labels)
    }

    @Test
    fun `AZERTY has 4 rows`() {
        assertEquals(4, KeyboardLayouts.azertyLetters.size)
    }

    @Test
    fun `QWERTY row 1 has correct letters Q-W-E-R-T-Y-U-I-O-P`() {
        val row1 = KeyboardLayouts.qwertyLetters[0]
        val labels = row1.map { it.label }
        assertEquals(listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"), labels)
    }

    @Test
    fun `QWERTY has 4 rows`() {
        assertEquals(4, KeyboardLayouts.qwertyLetters.size)
    }

    @Test
    fun `AZERTY row 3 has shift and delete keys`() {
        val row3 = KeyboardLayouts.azertyLetters[2]
        assertEquals(KeyType.SHIFT, row3.first().type)
        assertEquals(KeyType.DELETE, row3.last().type)
    }

    @Test
    fun `adaptive key exists only on AZERTY letters`() {
        assertEquals(1, KeyboardLayouts.azertyLetters.flatten().count { it.type == KeyType.ACCENT_ADAPTIVE })
        assertEquals(0, KeyboardLayouts.qwertyLetters.flatten().count { it.type == KeyType.ACCENT_ADAPTIVE })
        assertEquals(0, KeyboardLayouts.numbersRows.flatten().count { it.type == KeyType.ACCENT_ADAPTIVE })
        assertEquals(0, KeyboardLayouts.symbolsRows.flatten().count { it.type == KeyType.ACCENT_ADAPTIVE })
    }

    @Test
    fun `row 4 has layer switch, emoji, space, and return`() {
        val row4 = KeyboardLayouts.azertyLetters[3]
        val types = row4.map { it.type }
        assertTrue(types.contains(KeyType.LAYER_SWITCH))
        assertTrue(types.contains(KeyType.EMOJI))
        assertTrue(types.contains(KeyType.SPACE))
        assertTrue(types.contains(KeyType.RETURN))
    }

    @Test
    fun `lettersForLayout returns correct layout`() {
        assertSame(KeyboardLayouts.azertyLetters, KeyboardLayouts.lettersForLayout("azerty"))
        assertSame(KeyboardLayouts.qwertyLetters, KeyboardLayouts.lettersForLayout("qwerty"))
    }

    @Test
    fun `lettersForLayout defaults to azerty for unknown`() {
        assertSame(KeyboardLayouts.azertyLetters, KeyboardLayouts.lettersForLayout("dvorak"))
    }

    @Test
    fun `character keys output lowercase`() {
        val aKey = KeyboardLayouts.azertyLetters[0][0]
        assertEquals("A", aKey.label)
        assertEquals("a", aKey.output)
    }

    @Test
    fun `space key outputs space character`() {
        val spaceKey = KeyboardLayouts.azertyLetters[3].first { it.type == KeyType.SPACE }
        assertEquals(" ", spaceKey.output)
    }

    @Test
    fun `utility labels are localized without mutating shared layouts`() {
        val localized = KeyboardLayouts.localizeUtilityLabels(
            KeyboardLayouts.qwertyLetters,
            spaceLabel = "espacio",
            returnLabel = "intro",
        ).flatten()
        assertEquals("espacio", localized.first { it.type == KeyType.SPACE }.label)
        assertEquals("intro", localized.first { it.type == KeyType.RETURN }.label)
        assertEquals(
            "space",
            KeyboardLayouts.qwertyLetters.flatten().first { it.type == KeyType.SPACE }.label,
        )
    }

    @Test
    fun `numbers layout has 4 rows`() {
        assertEquals(4, KeyboardLayouts.numbersRows.size)
    }

    @Test
    fun `numbers row 1 has digits 1 through 0`() {
        val row1 = KeyboardLayouts.numbersRows[0]
        val labels = row1.map { it.label }
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), labels)
    }

    @Test
    fun `numbers row 4 has ABC layer switch to return to letters`() {
        assertEquals("ABC", KeyboardLayouts.numbersRows[3].first().label)
    }

    @Test
    fun `symbols layout has 4 rows`() {
        assertEquals(4, KeyboardLayouts.symbolsRows.size)
    }

    @Test
    fun `symbols row 1 has the Gboard math characters`() {
        val labels = KeyboardLayouts.symbolsRows[0].map { it.label }
        assertEquals(listOf("~", "`", "|", "\u2022", "\u221A", "\u03C0", "\u00F7", "\u00D7", "\u00B6", "\u2206"), labels)
    }

    @Test
    fun `symbols row 3 has a ?123 layer switch to return to numbers`() {
        val switchKey = KeyboardLayouts.symbolsRows[2].first { it.type == KeyType.LAYER_SWITCH }
        assertEquals("?123", switchKey.label)
    }

    @Test
    fun `numbers row 2 matches Gboard order`() {
        val labels = KeyboardLayouts.numbersRows[1].map { it.label }
        assertEquals(listOf("@", "#", "\u20AC", "_", "&", "-", "+", "(", ")", "/"), labels)
        assertEquals(labels, KeyboardLayouts.numbersRows[1].map { it.output })
    }

    @Test
    fun `numbers row 3 starts with the =lt toggle and has Gboard punctuation`() {
        val row3 = KeyboardLayouts.numbersRows[2]
        assertEquals("=\\<", row3.first().label)
        assertEquals(KeyType.LAYER_SWITCH, row3.first().type)
        assertEquals(KeyType.DELETE, row3.last().type)
        assertEquals(
            listOf("*", "\"", "'", ":", ";", "!", "?"),
            row3.filter { it.type == KeyType.CHARACTER }.map { it.output },
        )
        assertEquals(10f, row3.sumOf { it.widthMultiplier.toDouble() }.toFloat(), 0.001f)
    }

    @Test
    fun `symbols row 2 matches Gboard order`() {
        val labels = KeyboardLayouts.symbolsRows[1].map { it.label }
        assertEquals(listOf("\u00A3", "\u00A2", "\u20AC", "\u00A5", "^", "\u00B0", "=", "{", "}", "\\"), labels)
    }

    @Test
    fun `letters pages open the numbers page`() {
        assertEquals("123", KeyboardLayouts.azertyLetters[3].first { it.type == KeyType.LAYER_SWITCH }.label)
        for (letters in listOf(KeyboardLayouts.qwertyLetters, KeyboardLayouts.qwertzLetters)) {
            assertEquals("?123", letters[3].first { it.type == KeyType.LAYER_SWITCH }.label)
        }
    }

    @Test
    fun `Gboard letter pages have the Gboard bottom row`() {
        for (rows in listOf(KeyboardLayouts.qwertyLetters, KeyboardLayouts.qwertzLetters)) {
            val row4 = rows[3]
            assertEquals(
                listOf(KeyType.LAYER_SWITCH, KeyType.CHARACTER, KeyType.SPACE, KeyType.CHARACTER, KeyType.RETURN),
                row4.map { it.type },
            )
            assertEquals(listOf(1.5f, 1f, 5f, 1f, 1.5f), row4.map { it.widthMultiplier })
            assertEquals(listOf(",", " ", "."), row4.filter { it.type != KeyType.LAYER_SWITCH && it.type != KeyType.RETURN }.map { it.output })
            assertEquals(KeyboardLayouts.EMOJI_HINT, row4[1].hint)
        }
    }

    @Test
    fun `numbers and symbols pages have the 1234 key`() {
        for (rows in listOf(KeyboardLayouts.numbersRows, KeyboardLayouts.symbolsRows)) {
            val row4 = rows[3]
            assertEquals("ABC", row4[0].label)
            assertEquals("1234", row4[2].label)
            assertEquals(10f, row4.sumOf { it.widthMultiplier.toDouble() }.toFloat(), 0.001f)
        }
    }

    @Test
    fun `top row carries digit hints 1 to 0`() {
        for (rows in listOf(KeyboardLayouts.qwertyLetters, KeyboardLayouts.qwertzLetters)) {
            assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), rows[0].map { it.hint })
        }
    }

    @Test
    fun `QWERTY row 2 is centred with half-key spacers`() {
        for (row2 in listOf(KeyboardLayouts.qwertyLetters[1], KeyboardLayouts.qwertzLetters[1])) {
            assertEquals(
                listOf(KeyType.SPACER) + List(9) { KeyType.CHARACTER } + KeyType.SPACER,
                row2.map { it.type },
            )
            assertEquals(listOf(0.5f) + List(9) { 1f } + 0.5f, row2.map { it.widthMultiplier })
        }
    }

    @Test
    fun `AZERTY row 2 has no spacer`() {
        assertEquals(
            listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L", "M"),
            KeyboardLayouts.azertyLetters[1].map { it.label },
        )
        assertTrue(KeyboardLayouts.azertyLetters[1].all { it.type == KeyType.CHARACTER && it.widthMultiplier == 1f })
    }

    @Test
    fun `spacers carry no output`() {
        val spacers = (KeyboardLayouts.qwertyLetters + KeyboardLayouts.numbersRows + KeyboardLayouts.symbolsRows)
            .flatten()
            .filter { it.type == KeyType.SPACER }
        assertEquals(2, spacers.size)
        assertTrue(spacers.all { it.label.isEmpty() && it.output.isEmpty() })
    }
}
