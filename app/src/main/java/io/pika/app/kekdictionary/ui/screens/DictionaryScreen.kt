package io.pika.app.kekdictionary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.pika.app.kekdictionary.Palette
import io.pika.app.kekdictionary.ui.audio.rememberTtsController
import io.pika.app.kekdictionary.ui.data.DictionaryEntry
import io.pika.app.kekdictionary.ui.data.DictionaryRepository
import io.pika.app.kekdictionary.ui.data.TranslationDirection
import io.pika.app.kekdictionary.ui.data.translationDirections

@Composable
fun DictionaryScreen(modifier: Modifier = Modifier) {
    var selectedDirection by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<DictionaryEntry?>(null) }
    val tts = rememberTtsController()

    val direction = translationDirections[selectedDirection]

    // Tapping a word opens its full explanation with audio.
    val openEntry = selectedEntry
    if (openEntry != null) {
        WordDetailScreen(
            entry = openEntry,
            direction = direction,
            tts = tts,
            onBack = { selectedEntry = null },
            modifier = modifier
        )
        return
    }

    val results = remember(selectedDirection, query) {
        DictionaryRepository.search(direction, query)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "KEK Dictionary",
            color = Palette.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Khmer · English · Korean",
            color = Palette.TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Direction selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            translationDirections.forEachIndexed { index, dir ->
                DirectionChip(
                    direction = dir,
                    selected = index == selectedDirection,
                    onClick = { selectedDirection = index }
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            placeholder = {
                Text(
                    "Search in ${direction.source.displayName}…",
                    color = Palette.TextMuted
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = Palette.TextSecondary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Palette.Accent,
                unfocusedBorderColor = Palette.SurfaceVariant,
                focusedTextColor = Palette.TextPrimary,
                unfocusedTextColor = Palette.TextPrimary,
                cursorColor = Palette.Accent,
                focusedContainerColor = Palette.Surface,
                unfocusedContainerColor = Palette.Surface
            )
        )

        Text(
            text = "${results.size} ${if (results.size == 1) "word" else "words"}",
            color = Palette.TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matches.\nTry another word.",
                    color = Palette.TextMuted,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { entry ->
                    WordRow(
                        word = entry.text(direction.source),
                        onClick = { selectedEntry = entry }
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectionChip(
    direction: TranslationDirection,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) Palette.Accent.copy(alpha = 0.18f) else Palette.Surface,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = direction.shortLabel,
            color = if (selected) Palette.AccentSoft else Palette.TextSecondary,
            fontSize = 13.sp,
            maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun WordRow(
    word: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Palette.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = word,
            color = Palette.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Palette.TextMuted
        )
    }
}
