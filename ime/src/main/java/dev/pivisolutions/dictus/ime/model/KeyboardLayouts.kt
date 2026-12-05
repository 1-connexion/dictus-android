package dev.pivisolutions.dictus.ime.model

/**
 * Complete keyboard layout data for all layers, ported from the iOS Dictus app.
 *
 * Each layout is a List<List<KeyDefinition>> representing rows of keys.
 * Row 1-2: character keys. Row 3: shift + characters + delete. Row 4: utility keys.
 *
 * The AZERTY layout is the default for French users (fr_FR locale).
 * The QWERTY layout is used for English and Spanish, QWERTZ for German. These are defaults:
 * each keyboard language can be given any of the three (`KeyboardLayoutPreference`, #134).
 * Numbers and symbols layers are shared across all layouts.
 */
object KeyboardLayouts {

    val azertyLetters: List<List<KeyDefinition>> = listOf(
        listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P")
            .map { KeyDefinition(label = it, output = it.lowercase()) },
        listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L", "M")
            .map { KeyDefinition(label = it, output = it.lowercase()) },
        listOf(
            KeyDefinition("\u21E7", type = KeyType.SHIFT, widthMultiplier = 1.5f),
            KeyDefinition("W", output = "w"),
            KeyDefinition("X", output = "x"),
            KeyDefinition("C", output = "c"),
            KeyDefinition("V", output = "v"),
            KeyDefinition("B", output = "b"),
            KeyDefinition("N", output = "n"),
            KeyDefinition("'", type = KeyType.ACCENT_ADAPTIVE),
            KeyDefinition("\u232B", type = KeyType.DELETE, widthMultiplier = 1.5f),
        ),
        bottomRow(layerSwitchLabel = "123"),
    )

    /**
     * QWERTY in the Gboard style: digits 1-0 as hints in the corner of the top row (a long
     * press types them), row 2 with a 0.5 spacer at each end, then shift + 7 letters + delete
     * and the Gboard bottom row (see [gboardBottomRow]).
     */
    val qwertyLetters: List<List<KeyDefinition>> = gboardLetters(
        top = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        row3 = listOf("Z", "X", "C", "V", "B", "N", "M"),
    )

    /**
     * QWERTZ, the German default, in the Gboard style: the same grid as QWERTY with Z and Y
     * swapped. There are no keys for ü, ö, ä and ß: they are long presses on U, O, A and S, as on
     * Gboard.
     */
    val qwertzLetters: List<List<KeyDefinition>> = gboardLetters(
        top = listOf("Q", "W", "E", "R", "T", "Z", "U", "I", "O", "P"),
        row3 = listOf("Y", "X", "C", "V", "B", "N", "M"),
    )

    /**
     * Russian ЙЦУКЕН as Gboard draws it: 11 columns, digit hints on the first ten keys of the top
     * row, ё and ъ on long presses of е and ь. Shift and delete take one column each.
     */
    val jcukenLetters: List<List<KeyDefinition>> = listOf(
        listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х").mapIndexed { index, letter ->
            KeyDefinition(label = letter, output = letter, hint = (index + 1).takeIf { it <= 10 }?.let { (it % 10).toString() })
        },
        listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э")
            .map { KeyDefinition(label = it, output = it) },
        listOf(KeyDefinition("\u21E7", type = KeyType.SHIFT)) +
            listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю").map { KeyDefinition(label = it, output = it) } +
            KeyDefinition("\u232B", type = KeyType.DELETE),
        gboardBottomRow(layerSwitchLabel = LABEL_NUMBERS, columns = 11),
    )

    private fun gboardLetters(top: List<String>, row3: List<String>): List<List<KeyDefinition>> = listOf(
        top.mapIndexed { index, letter ->
            KeyDefinition(label = letter, output = letter.lowercase(), hint = ((index + 1) % 10).toString())
        },
        listOf(spacer(0.5f)) +
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
                .map { KeyDefinition(label = it, output = it.lowercase()) } +
            spacer(0.5f),
        listOf(KeyDefinition("\u21E7", type = KeyType.SHIFT, widthMultiplier = 1.5f)) +
            row3.map { KeyDefinition(label = it, output = it.lowercase()) } +
            KeyDefinition("\u232B", type = KeyType.DELETE, widthMultiplier = 1.5f),
        gboardBottomRow(layerSwitchLabel = LABEL_NUMBERS),
    )

    /** Gboard's "?123" page: digits, then the common symbols, `=\<` opens the second page. */
    val numbersRows: List<List<KeyDefinition>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
            .map { KeyDefinition(label = it, output = it) },
        listOf("@", "#", "\u20AC", "_", "&", "-", "+", "(", ")", "/")
            .map { KeyDefinition(label = it, output = it) },
        pageRow(LABEL_SYMBOLS, listOf("*", "\"", "'", ":", ";", "!", "?")),
        gboardBottomRow(layerSwitchLabel = LABEL_LETTERS, numpad = true),
    )

    /** Gboard's `=\<` page; the toggle on the left goes back to "?123". */
    val symbolsRows: List<List<KeyDefinition>> = listOf(
        listOf("~", "`", "|", "\u2022", "\u221A", "\u03C0", "\u00F7", "\u00D7", "\u00B6", "\u2206")
            .map { KeyDefinition(label = it, output = it) },
        listOf("\u00A3", "\u00A2", "\u20AC", "\u00A5", "^", "\u00B0", "=", "{", "}", "\\")
            .map { KeyDefinition(label = it, output = it) },
        pageRow(LABEL_NUMBERS, listOf("%", "\u00A9", "\u00AE", "\u2122", "\u2713", "[", "]")),
        gboardBottomRow(layerSwitchLabel = LABEL_LETTERS, numpad = true),
    )

    /** Gboard's "1234" page: a plain number pad. */
    val numpadRows: List<List<KeyDefinition>> = listOf(
        listOf("1", "2", "3", "-").map { KeyDefinition(label = it, output = it) },
        listOf("4", "5", "6", "+").map { KeyDefinition(label = it, output = it) },
        listOf("7", "8", "9", ".").map { KeyDefinition(label = it, output = it) },
        listOf(
            KeyDefinition(LABEL_LETTERS, type = KeyType.LAYER_SWITCH),
            KeyDefinition(",", output = ","),
            KeyDefinition("0", output = "0"),
            KeyDefinition("\u21B5", type = KeyType.RETURN),
        ),
    )

    /** Third row of the symbol pages: toggle (1.5), seven keys, delete (1.5). */
    private fun pageRow(toggleLabel: String, chars: List<String>): List<KeyDefinition> =
        listOf(KeyDefinition(toggleLabel, type = KeyType.LAYER_SWITCH, widthMultiplier = 1.5f)) +
            chars.map { KeyDefinition(label = it, output = it) } +
            KeyDefinition("\u232B", type = KeyType.DELETE, widthMultiplier = 1.5f)

    /**
     * Gboard's bottom row: page switch 1.5, comma 1 (long press: emoji; on the symbol pages the
     * "1234" key instead takes the place beside it), space 5, period 1, return 1.5.
     */
    private fun gboardBottomRow(
        layerSwitchLabel: String,
        numpad: Boolean = false,
        columns: Int = 10,
    ): List<KeyDefinition> = listOf(
        KeyDefinition(layerSwitchLabel, type = KeyType.LAYER_SWITCH, widthMultiplier = 1.5f),
        KeyDefinition(",", output = ",", hint = if (numpad) null else EMOJI_HINT,
            accents = if (numpad) null else listOf(EMOJI_HINT)),
    ) + (if (numpad) listOf(KeyDefinition(LABEL_NUMPAD, type = KeyType.LAYER_SWITCH)) else emptyList()) + listOf(
        KeyDefinition("space", output = " ", type = KeyType.SPACE, widthMultiplier = if (numpad) 4f else (columns - 5).toFloat()),
        KeyDefinition(".", output = "."),
        KeyDefinition("\u21B5", type = KeyType.RETURN, widthMultiplier = 1.5f),
    )

    const val LABEL_LETTERS = "ABC"
    const val LABEL_NUMBERS = "?123"
    const val LABEL_SYMBOLS = "=\\<"
    const val LABEL_NUMPAD = "1234"
    const val EMOJI_HINT = "\uD83D\uDE0A"

    /**
     * Row 4 of every page, as iOS draws it without the globe key (`bottomRow`): 123/ABC 1.25,
     * emoji 1.25, space 5.5, return 2.0, so the row totals 10 units and is the same on the
     * letters and symbols pages; only the page switch label changes.
     */
    private fun bottomRow(layerSwitchLabel: String): List<KeyDefinition> = listOf(
        KeyDefinition(layerSwitchLabel, type = KeyType.LAYER_SWITCH, widthMultiplier = 1.25f),
        KeyDefinition("\uD83D\uDE0A", type = KeyType.EMOJI, widthMultiplier = 1.25f),
        KeyDefinition("space", output = " ", type = KeyType.SPACE, widthMultiplier = 5.5f),
        KeyDefinition("\u21B5", type = KeyType.RETURN, widthMultiplier = 2.0f),
    )

    private fun spacer(widthMultiplier: Float) =
        KeyDefinition(label = "", output = "", type = KeyType.SPACER, widthMultiplier = widthMultiplier)

    /**
     * Returns the letter layout for the given layout name.
     * Defaults to AZERTY if the layout name is not recognized.
     */
    fun lettersForLayout(layout: String): List<List<KeyDefinition>> = when (layout) {
        "azerty" -> azertyLetters
        "qwerty" -> qwertyLetters
        "qwertz" -> qwertzLetters
        "jcuken" -> jcukenLetters
        else -> azertyLetters
    }

    /** Applies profile-owned labels without mutating shared layout definitions. */
    fun localizeUtilityLabels(
        rows: List<List<KeyDefinition>>,
        spaceLabel: String,
        returnLabel: String,
    ): List<List<KeyDefinition>> = rows.map { row ->
        row.map { key ->
            when (key.type) {
                KeyType.SPACE -> key.copy(label = spaceLabel)
                KeyType.RETURN -> key.copy(label = returnLabel)
                else -> key
            }
        }
    }
}
