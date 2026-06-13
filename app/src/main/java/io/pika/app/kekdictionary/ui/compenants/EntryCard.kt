package io.pika.app.kekdictionary.ui.compenants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.pika.app.kekdictionary.ui.screens.DictionaryEntry
import io.pika.app.kekdictionary.Palette
import io.pika.app.kekdictionary.ui.screens.TranslationDirection

/**
 * A single lookup result: the source word on top, an arrow, then the target
 * translation with its romanization underneath.
 */
@Composable
fun EntryCard(
    entry: DictionaryEntry,
    direction: TranslationDirection,
    modifier: Modifier = Modifier
) {
    val sourceText = entry.text(direction.source)
    val sourceRom = entry.romanization(direction.source)
    val targetText = entry.text(direction.target)
    val targetRom = entry.romanization(direction.target)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Palette.Surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sourceText,
                    color = Palette.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = entry.category,
                    color = Palette.TextMuted,
                    fontSize = 12.sp
                )
            }
            if (sourceRom.isNotEmpty()) {
                Text(
                    text = sourceRom,
                    color = Palette.TextMuted,
                    fontSize = 13.sp
                )
            }

            Text(
                text = "↓",
                color = Palette.Accent,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = targetText,
                color = Palette.AccentSoft,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            if (targetRom.isNotEmpty()) {
                Text(
                    text = targetRom,
                    color = Palette.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}
