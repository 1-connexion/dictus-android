package dev.pivisolutions.dictus.core.preferences

/**
 * Keyboard height steps stored in [PreferenceKeys.KEYBOARD_HEIGHT], as Gboard's "Keyboard height"
 * setting: a factor on the key rows' height. A missing or unknown value is [NORMAL].
 */
object KeyboardHeight {
    const val EXTRA_SHORT = "extra_short"
    const val SHORT = "short"
    const val NORMAL = "normal"
    const val TALL = "tall"
    const val EXTRA_TALL = "extra_tall"

    /** Stored values offered in Settings, in display order. */
    val SUPPORTED: List<String> = listOf(EXTRA_SHORT, SHORT, NORMAL, TALL, EXTRA_TALL)

    /** The factor applied to the row height for [stored]. */
    fun scale(stored: String?): Float = when (stored?.trim()?.lowercase()) {
        EXTRA_SHORT -> 0.80f
        SHORT -> 0.90f
        TALL -> 1.12f
        EXTRA_TALL -> 1.25f
        else -> 1f
    }
}
