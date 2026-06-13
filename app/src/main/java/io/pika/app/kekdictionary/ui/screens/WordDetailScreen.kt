package io.pika.app.kekdictionary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.pika.app.kekdictionary.Palette
import io.pika.app.kekdictionary.ui.audio.TtsController
import io.pika.app.kekdictionary.ui.data.DictionaryEntry
import io.pika.app.kekdictionary.ui.data.Language
import io.pika.app.kekdictionary.ui.data.TranslationDirection

/**
 * Full explanation of a single word: its form in every language with a
 * romanized pronunciation and a tap-to-listen audio button. The [direction]
 * decides which language is shown first (the source the user searched in).
 */
@Composable
fun WordDetailScreen(
    entry: DictionaryEntry,
    direction: TranslationDirection,
    tts: TtsController,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Source first, then target, then the remaining language.
    val ordered = buildList {
        add(direction.source)
        if (direction.target != direction.source) add(direction.target)
        Language.entries.forEach { if (it !in this) add(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Palette.TextPrimary
                )
            }
            Text(
                text = entry.text(direction.source),
                color = Palette.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Text(
            text = entry.category,
            color = Palette.TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ordered.forEachIndexed { index, language ->
                LanguageCard(
                    language = language,
                    word = entry.text(language),
                    romanization = entry.romanization(language),
                    isSource = index == 0,
                    tts = tts
                )
            }
        }

        // Bottom breathing room
        Text(text = "", modifier = Modifier.padding(bottom = 16.dp))
    }
}

@Composable
private fun LanguageCard(
    language: Language,
    word: String,
    romanization: String,
    isSource: Boolean,
    tts: TtsController
) {
    val available = tts.isAvailable(language)

    val cardModifier = Modifier
        .fillMaxWidth()
        .let {
            if (isSource) it.border(1.dp, Palette.Accent, RoundedCornerShape(16.dp)) else it
        }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Palette.Surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.displayName,
                    color = Palette.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = word,
                    color = if (isSource) Palette.TextPrimary else Palette.AccentSoft,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (romanization.isNotEmpty()) {
                    Text(
                        text = romanization,
                        color = Palette.TextSecondary,
                        fontSize = 14.sp
                    )
                }
                if (!available) {
                    Text(
                        text = "Audio not available on this device",
                        color = Palette.TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            IconButton(
                onClick = { tts.speak(word, language) },
                enabled = available,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (available) Palette.Accent.copy(alpha = 0.18f)
                        else Palette.SurfaceVariant
                    )
            ) {
                Icon(
                    imageVector = if (available) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = "Listen",
                    tint = if (available) Palette.Accent else Palette.TextMuted
                )
            }
        }
    }
}
