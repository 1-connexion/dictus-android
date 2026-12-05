package dev.pivisolutions.dictus.ime.ui

import dev.pivisolutions.dictus.ime.input.DeleteSwipeMove
import dev.pivisolutions.dictus.ime.input.DeleteWordSwipe
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import kotlin.math.abs
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.pivisolutions.dictus.ime.input.ReturnKeyRole
import dev.pivisolutions.dictus.ime.model.KeyDefinition
import dev.pivisolutions.dictus.ime.model.KeyType
import dev.pivisolutions.dictus.ime.language.LongPressAccents
import dev.pivisolutions.dictus.ime.model.FrenchAdaptiveKey

/** Width of a [multiplier]-unit slot on the pitch of [keyUnit] + [gap] (Gboard's grid). */
internal fun gridSlotWidth(keyUnit: Dp, gap: Dp, multiplier: Float): Dp =
    keyUnit * multiplier + gap * (multiplier - 1f)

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
    onLanguageSwipe: (Int) -> Unit = {},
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
    val onGrid = abs(keys.sumOf { it.widthMultiplier.toDouble() } - 10.0) < 0.01
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val keyUnit = (maxWidth - ROW_EDGE_PADDING * 2 - KEY_GAP * 9) / 10
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ROW_EDGE_PADDING),
        horizontalArrangement = Arrangement.spacedBy(KEY_GAP),
    ) {
        keys.forEachIndexed { keyIndex, key ->
            val slot = if (onGrid) {
                Modifier.width(gridSlotWidth(keyUnit, KEY_GAP, key.widthMultiplier))
            } else {
                Modifier.weight(key.widthMultiplier)
            }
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
                onLanguageSwipe = onLanguageSwipe,
                touchArea = keyTouchArea(density, keyIndex, keys.size, rowIndex, rowCount),
                returnKeyRole = returnKeyRole,
                onSwipedWord = onSwipedWord,
                modifier = slot,
            )
        }
    }
    }
}
