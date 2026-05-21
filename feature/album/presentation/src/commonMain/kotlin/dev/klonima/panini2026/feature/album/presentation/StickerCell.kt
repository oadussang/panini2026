package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.klonima.panini2026.feature.catalog.api.Sticker
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Single 56dp square showing a sticker number. Filled with the primary color
 * when owned, outlined otherwise. Tap toggles ownership; the click goes
 * through [onClick] so the cell stays unaware of the store / repository.
 */
@Composable
internal fun StickerCell(
    sticker: Sticker,
    owned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val backgroundColor = if (owned) cs.primary else cs.surface
    val textColor = if (owned) cs.onPrimary else cs.onSurface
    Box(
        modifier = modifier
            .size(38.dp, 24.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .border(
                width = if (owned) 0.dp else 1.dp,
                color = cs.outlineVariant,
                shape = RoundedCornerShape(6.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${sticker.team}.${sticker.number.toString().padStart(2,'0')}",
            color = textColor,
            // Compose iOS otherwise inherits an asymmetric font-metric padding
            // that makes short strings look top-heavy inside a 24dp box.
            // `Trim.Both` strips the ascent/descent gaps and `Alignment.Center`
            // re-centers the glyph row inside the assigned line box — gives a
            // pixel-equivalent layout on Android and iOS.
            style = MaterialTheme.typography.titleMedium.copy(
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both,
                ),
            ),
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 10.sp,
            textAlign = TextAlign.Center,
        )
    }
}

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun StickerCellPreview_NotOwned() {
    StickerCell(sticker = sampleSticker(number = 2), owned = false, onClick = {})
}

@Preview
@Composable
internal fun StickerCellPreview_Owned() {
    StickerCell(sticker = sampleSticker(number = 2), owned = true, onClick = {})
}

@Preview
@Composable
internal fun StickerCellPreview_DoubleDigit() {
    StickerCell(sticker = sampleSticker(number = 18), owned = false, onClick = {})
}
