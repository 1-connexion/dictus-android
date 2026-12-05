package dev.pivisolutions.dictus.ime.language

/**
 * Russian profile: the ЙЦУКЕН layout and its long presses (ё on е, ъ on ь).
 *
 * WHY no autocorrect: there is no Russian dictionary yet, so the keyboard only types. Dictation
 * (Whisper, Parakeet) is independent of this and does support Russian.
 */
val russianLanguageProfile = LanguageProfile(
    code = "ru",
    displayName = "Русский",
    shortCode = "RU",
    defaultLayout = KeyboardLayout.JCUKEN,
    spaceLabel = "пробел",
    returnLabel = "ввод",
    dictionaryAssetName = "dict_ru.txt",
    nativeDictionaryAssetName = "ru_spellcheck.dict",
    supportsAutocorrect = false,
    autocorrectEnabledByDefault = false,
    overrides = emptyMap(),
    accentMap = emptyMap(),
    longPressAccents = mapOf(
        "е" to listOf("ё"),
        "ь" to listOf("ъ"),
    ),
    contractionPrefixes = emptyList(),
)
