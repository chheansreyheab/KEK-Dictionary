package io.pika.app.kekdictionary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.pika.app.kekdictionary.Palette
import io.pika.app.kekdictionary.ui.audio.TtsController
import io.pika.app.kekdictionary.ui.data.DictionaryEntry
import io.pika.app.kekdictionary.ui.data.Language
import io.pika.app.kekdictionary.ui.data.TranslationDirection

/**
 * Dictionary-style explanation of one word for the chosen [direction]:
 * the source headword with its pronunciation and part of speech, then the
 * translation into the target language only (e.g. EN→KH shows Khmer).
 */
@Composable
fun WordDetailScreen(
    entry: DictionaryEntry,
    direction: TranslationDirection,
    tts: TtsController,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val source = direction.source
    val target = direction.target

    val headword = entry.text(source)
    val pronunciation = entry.pronunciation(source)

    // Meaning #1 is the primary translation; any extra senses follow.
    val meanings = buildList {
        add(MeaningView(entry.pos, entry.text(target), entry.romanization(target)))
        entry.senses.forEach {
            add(MeaningView(it.pos, it.text(target), it.romanization(target)))
        }
    }.filter { it.text.isNotBlank() }
    val multipleMeanings = meanings.size > 1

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
                text = source.displayName,
                color = Palette.TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {

            // Headword + pronunciation + part of speech + listen
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = headword,
                    color = Palette.TextPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                ListenButton(
                    text = headword,
                    language = source,
                    tts = tts
                )
            }

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pronunciation.isNotEmpty()) {
                    Text(
                        text = "/$pronunciation/",
                        color = Palette.TextSecondary,
                        fontSize = 16.sp
                    )
                }
                if (entry.pos.isNotEmpty() && !multipleMeanings) {
                    Text(
                        text = entry.pos,
                        color = Palette.TextMuted,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            Text(
                text = entry.category,
                color = Palette.TextMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Divider()

            // Translation(s) into the target language only
            Text(
                text = if (multipleMeanings)
                    "${target.displayName} — ${meanings.size} meanings"
                else
                    "${target.displayName} translation",
                color = Palette.TextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            if (multipleMeanings) {
                meanings.forEachIndexed { index, meaning ->
                    MeaningRow(
                        number = index + 1,
                        meaning = meaning,
                        target = target,
                        tts = tts,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                MeaningRow(
                    number = null,
                    meaning = meanings.first(),
                    target = target,
                    tts = tts,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (!tts.isAvailable(target)) {
                Text(
                    text = "Audio not available for ${target.displayName} on this device",
                    color = Palette.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Text(text = "", modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

/** One meaning resolved to the target language for display. */
private data class MeaningView(val pos: String, val text: String, val rom: String)

@Composable
private fun MeaningRow(
    number: Int?,
    meaning: MeaningView,
    target: Language,
    tts: TtsController,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (number != null) {
            Text(
                text = "$number.",
                color = Palette.Accent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 10.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            if (meaning.pos.isNotEmpty()) {
                Text(
                    text = meaning.pos,
                    color = Palette.TextMuted,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic
                )
            }
            Text(
                text = meaning.text,
                color = Palette.AccentSoft,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            if (meaning.rom.isNotEmpty()) {
                Text(
                    text = meaning.rom,
                    color = Palette.TextSecondary,
                    fontSize = 15.sp
                )
            }
        }
        ListenButton(
            text = meaning.text,
            language = target,
            tts = tts
        )
    }
}

@Composable
private fun Divider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .height(1.dp)
            .background(Palette.SurfaceVariant)
    ) {}
}

@Composable
private fun ListenButton(
    text: String,
    language: Language,
    tts: TtsController
) {
    val available = tts.isAvailable(language)
    IconButton(
        onClick = { tts.speak(text, language) },
        enabled = available,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (available) Palette.Accent.copy(alpha = 0.18f) else Palette.SurfaceVariant
            )
    ) {
        Icon(
            imageVector = if (available) Icons.AutoMirrored.Filled.VolumeUp
            else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = "Listen",
            tint = if (available) Palette.Accent else Palette.TextMuted
        )
    }
}
