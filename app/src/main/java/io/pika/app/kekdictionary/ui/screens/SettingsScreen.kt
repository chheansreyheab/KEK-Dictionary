package io.pika.app.kekdictionary.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import io.pika.app.kekdictionary.Palette
import io.pika.app.kekdictionary.ui.data.DictionaryRepository
import io.pika.app.kekdictionary.ui.data.translationDirections
import io.pika.app.kekdictionary.ui.theme.ThemeMode

/** Replace with your hosted policy before publishing. */
private const val PRIVACY_POLICY_URL =
    "https://pika-apps.github.io/kek-dictionary/privacy-policy"

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            color = Palette.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        SectionCard {
            SettingsRow(
                icon = Icons.Outlined.DarkMode,
                title = "Theme",
                value = themeMode.label,
                onClick = { showThemeDialog = true }
            )
        }

        SectionCard {
            SettingsRow(
                icon = Icons.Outlined.StarRate,
                title = "Rate app",
                value = "Open in Play Store",
                onClick = { openPlayStore(context) }
            )
            RowDivider()
            SettingsRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "Privacy policy",
                value = "View in browser",
                onClick = { openUrl(context, PRIVACY_POLICY_URL) }
            )
        }

        SectionCard {
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = "About app",
                value = "Khmer · English · Korean dictionary",
                onClick = { showAboutDialog = true }
            )
            RowDivider()
            SettingsRow(
                icon = Icons.Outlined.Android,
                title = "App version",
                value = versionName,
                onClick = null
            )
        }
    }

    if (showThemeDialog) {
        ThemeDialog(
            current = themeMode,
            onSelect = {
                onThemeChange(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Palette.Surface)
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: (() -> Unit)?
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(horizontal = 16.dp, vertical = 14.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Palette.Accent,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(
                text = title,
                color = Palette.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                color = Palette.TextMuted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun RowDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 56.dp)
            .height(1.dp)
            .background(Palette.SurfaceVariant)
    ) {}
}

@Composable
private fun ThemeDialog(
    current: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Palette.Accent)
            }
        },
        title = { Text("Theme", color = Palette.TextPrimary) },
        containerColor = Palette.Surface,
        text = {
            Column {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = mode == current,
                            onClick = { onSelect(mode) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Palette.Accent,
                                unselectedColor = Palette.TextMuted
                            )
                        )
                        Text(
                            text = mode.label,
                            color = Palette.TextPrimary,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Palette.Accent)
            }
        },
        title = { Text("KEK Dictionary", color = Palette.TextPrimary) },
        containerColor = Palette.Surface,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "A simple offline dictionary bridging Khmer (ខ្មែរ), " +
                        "English, and Korean (한국어).",
                    color = Palette.TextSecondary,
                    fontSize = 15.sp
                )
                Text(
                    text = "Translation directions",
                    color = Palette.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                translationDirections.forEach { direction ->
                    Text(
                        text = "•  ${direction.label}",
                        color = Palette.AccentSoft,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = "${DictionaryRepository.entries.size} words across " +
                        "${DictionaryRepository.categories.size} categories.",
                    color = Palette.TextMuted,
                    fontSize = 13.sp
                )
            }
        }
    )
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun openPlayStore(context: Context) {
    val appId = context.packageName
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appId"))
        )
    } catch (e: ActivityNotFoundException) {
        openUrl(context, "https://play.google.com/store/apps/details?id=$appId")
    }
}
