package dev.pivisolutions.dictus.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pivisolutions.dictus.core.theme.LocalDictusColors
import dev.pivisolutions.dictus.ime.language.SupportedLanguage

/** The keyboard languages the held space bar offers, and the one in use. */
internal data class SpaceLanguages(val all: List<SupportedLanguage>, val active: SupportedLanguage)

internal val LocalSpaceLanguages = compositionLocalOf<SpaceLanguages?> { null }

internal val LANGUAGE_POPUP_ITEM_HEIGHT = 48.dp
internal val LANGUAGE_POPUP_WIDTH = 176.dp
internal val LANGUAGE_POPUP_GAP = 8.dp

private val SELECTION = Color(0xFFFFB870)
private val SELECTION_TEXT = Color(0xFF3A2A10)

/**
 * Gboard's language menu above the space bar: one row per language, the highlighted one in a
 * peach pill. The finger that holds the space bar slides to a row and lifts to pick it.
 */
@Composable
internal fun LanguagePopup(
    languages: List<SupportedLanguage>,
    highlighted: SupportedLanguage?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .size(width = LANGUAGE_POPUP_WIDTH, height = LANGUAGE_POPUP_ITEM_HEIGHT * languages.size + 8.dp)
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(LocalDictusColors.current.keyBackground)
            .padding(vertical = 4.dp),
    ) {
        languages.forEach { language ->
            val selected = language == highlighted
            Row(
                modifier = Modifier
                    .size(width = LANGUAGE_POPUP_WIDTH, height = LANGUAGE_POPUP_ITEM_HEIGHT)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) SELECTION else Color.Transparent)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val color = if (selected) SELECTION_TEXT else LocalDictusColors.current.keyText
                Text(language.profile.displayName, color = color, fontSize = 17.sp)
                Text(language.profile.shortCode, color = color.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** The row under a finger that holds the space bar: [dyPx] is its height above the key's top edge. */
internal fun languageAtDistance(languages: List<SupportedLanguage>, active: SupportedLanguage, dyPx: Float, gapPx: Float, itemPx: Float): SupportedLanguage {
    if (dyPx <= 0f) return active
    val fromBottom = ((dyPx - gapPx) / itemPx).toInt().coerceIn(0, languages.lastIndex)
    return languages[languages.lastIndex - fromBottom]
}
