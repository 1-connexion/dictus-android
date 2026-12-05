package dev.pivisolutions.dictus.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pivisolutions.dictus.core.theme.DictusColors
import dev.pivisolutions.dictus.core.theme.LocalDictusColors

private val GBOARD_SELECTION = Color(0xFFFFB870)
private val GBOARD_SELECTION_TEXT = Color(0xFF3A2A10)

/**
 * Accent strip content shown above a long-pressed key.
 *
 * This composable only renders the strip. Positioning is handled by the caller so
 * the popup can stay anchored to the pressed key.
 */
@Composable
fun AccentPopup(
    accents: List<String>,
    highlightedIndex: Int?,
    cellWidth: Dp,
    onAccentSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (accents.isEmpty()) return

    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(LocalDictusColors.current.keyBackground),
    ) {
        accents.forEachIndexed { index, accent ->
            val highlighted = highlightedIndex == index
            Box(
                modifier = Modifier
                    .size(width = cellWidth, height = 52.dp)
                    .clickable { onAccentSelected(accent) },
                contentAlignment = Alignment.Center,
            ) {
                // Gboard: the selected option sits in a round peach badge with dark text.
                Box(
                    modifier = Modifier
                        .size(minOf(cellWidth, 44.dp))
                        .clip(CircleShape)
                        .background(if (highlighted) GBOARD_SELECTION else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = accent,
                        color = if (highlighted) GBOARD_SELECTION_TEXT else LocalDictusColors.current.keyText,
                        fontSize = 24.sp,
                    )
                }
            }
        }
    }
}
