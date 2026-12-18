package dev.pivisolutions.dictus.ime.ui

import dev.pivisolutions.dictus.ime.language.SupportedLanguage
import dev.pivisolutions.dictus.ime.input.DeleteSwipeMove
import dev.pivisolutions.dictus.ime.input.DeleteWordSwipe
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import kotlin.math.abs
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import dev.pivisolutions.dictus.ime.input.ReturnKeyRole
import dev.pivisolutions.dictus.ime.model.KeyDefinition
import dev.pivisolutions.dictus.ime.model.KeyType
import dev.pivisolutions.dictus.ime.language.LongPressAccents
import dev.pivisolutions.dictus.ime.model.FrenchAdaptiveKey

/**
 * The gap as a share of a key's width on a phone (5 dp on a 33.8 dp key). A weight cannot know
 * the width, so it carries the gap at this ratio; the error on other screens is under a pixel.
 */
private const val GAP_TO_KEY_RATIO = 0.15f

/**
 * Weight of a [multiplier]-unit slot on Gboard's grid: [multiplier] keys plus the gaps its slot
 * covers (a 1.5 key spans half a gap more, a 0.5 spacer half a gap less). The row spaces its
 * items by one gap, so with these weights every row has the same 10 columns.
 */
internal fun gridSlotWeight(multiplier: Float): Float = multiplier + (multiplier - 1f) * GAP_TO_KEY_RATIO

/**
 * Renders a single horizontal row of keyboard keys.
 *
 * Each key receives a weight proportional to its widthMultiplier so that
 * wider keys (shift, space, delete) take up more horizontal space. A [KeyType.SPACER] only
 * takes its share of the width: nothing is drawn there and a touch on it does nothing.
 *
 * [rowIndex] of [rowCount] places the row in the grid, for the keys' touch areas
 * ([keyTouchArea]); a row alone is the whole grid.
 */
@Composable
fun KeyRow(
    keys: List<KeyDefinition>,
    isShifted: Boolean,
    isCapsLock: Boolean = false,
    onKeyPress: (KeyDefinition) -> Unit,
    onDeleteWord: () -> Unit = {},
    onDeleteSwipeMove: (DeleteSwipeMove) -> DeleteWordSwipe.Change? = { null },
    onDeleteSwipeEnd: () -> Unit = {},
    onAccentSelected: (String) -> Unit,
    longPressAccents: Map<Char, List<String>> = emptyMap(),
    onKeySound: (KeyType) -> Unit = {},
    labelsVisible: Boolean = true,
    onTrackpadActiveChange: (Boolean) -> Unit = {},
    onTrackpadMove: (Int) -> Unit = {},
    onLanguageSelected: (SupportedLanguage) -> Unit = {},
    frenchAdaptiveKeyState: FrenchAdaptiveKey.State = FrenchAdaptiveKey.DEFAULT,
    onFrenchAdaptiveVariant: (String) -> Unit = {},
    rowIndex: Int = 0,
    rowCount: Int = 1,
    returnKeyRole: ReturnKeyRole = ReturnKeyRole.NEWLINE,
    onSwipedWord: (readings: List<String>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // Gboard's grid: every row sits on the same 10 columns, so a key is under the one above it.
    // A row of 10 units is laid out on the pitch of key + gap, whatever its spacers and wide keys:
    // a 1.5 key is 1.5 keys plus half a gap wide, a 0.5 spacer is half a key minus half a gap.
    val unitSum = keys.sumOf { it.widthMultiplier.toDouble() }
    val onGrid = abs(unitSum - 10.0) < 0.01 || abs(unitSum - 11.0) < 0.01
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_EDGE_PADDING),
        horizontalArrangement = Arrangement.spacedBy(KEY_GAP),
    ) {
        keys.forEachIndexed { keyIndex, key ->
            val slot = Modifier.weight(if (onGrid) gridSlotWeight(key.widthMultiplier) else key.widthMultiplier)
            if (key.type == KeyType.SPACER) {
                Spacer(modifier = slot)
                return@forEachIndexed
            }
            val renderedKey = if (key.type == KeyType.ACCENT_ADAPTIVE) {
                key.copy(
                    label = frenchAdaptiveKeyState.label,
                    output = frenchAdaptiveKeyState.label,
                    accents = frenchAdaptiveKeyState.variants.takeIf { it.isNotEmpty() },
                )
            } else {
                key
            }
            val displayChar = when (renderedKey.type) {
                KeyType.CHARACTER -> {
                    val baseChar = renderedKey.output.firstOrNull()
                    if (baseChar != null) {
                        if (isShifted) baseChar.uppercaseChar() else baseChar.lowercaseChar()
                    } else {
                        null
                    }
                }
                else -> null
            }
            val letterAccents = renderedKey.accents ?: displayChar?.let { character ->
                longPressAccents[character.lowercaseChar()]?.map { accent ->
                    if (character.isUpperCase()) LongPressAccents.shifted(accent) else accent
                }
            }
            // Gboard's digit hint: the digit is the last option of a long press.
            val digitHint = renderedKey.hint?.takeIf { hint -> hint.length == 1 && hint[0].isDigit() }
            val accentChars = if (digitHint != null) (letterAccents ?: emptyList()) + digitHint else letterAccents

            KeyButton(
                key = renderedKey,
                isShifted = isShifted,
                isCapsLock = isCapsLock,
                onPress = { onKeyPress(renderedKey) },
                onDeleteWord = onDeleteWord,
                onDeleteSwipeMove = onDeleteSwipeMove,
                onDeleteSwipeEnd = onDeleteSwipeEnd,
                accentChars = accentChars,
                onAccentSelected = if (renderedKey.type == KeyType.ACCENT_ADAPTIVE) {
                    onFrenchAdaptiveVariant
                } else {
                    onAccentSelected
                },
                onSound = onKeySound,
                labelsVisible = labelsVisible,
                onTrackpadActiveChange = onTrackpadActiveChange,
                onTrackpadMove = onTrackpadMove,
                onLanguageSelected = onLanguageSelected,
                touchArea = keyTouchArea(density, keyIndex, keys.size, rowIndex, rowCount),
                returnKeyRole = returnKeyRole,
                onSwipedWord = onSwipedWord,
                modifier = slot,
            )
        }
    }
}
