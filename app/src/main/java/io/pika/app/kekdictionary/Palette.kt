package io.pika.app.kekdictionary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The full set of screen colors for one appearance (light or dark). */
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val accent: Color,
    val accentSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
)

val DarkColors = AppColors(
    background = Color(0xFF0C1A18),
    surface = Color(0xFF132623),
    surfaceVariant = Color(0xFF1C332F),
    accent = Color(0xFF2EC4B6),
    accentSoft = Color(0xFF8AE0D6),
    textPrimary = Color(0xFFEAF4F2),
    textSecondary = Color(0xFF9FB8B4),
    textMuted = Color(0xFF6E8783),
)

val LightColors = AppColors(
    background = Color(0xFFF4FBFA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE2EFEC),
    accent = Color(0xFF1F9E91),
    accentSoft = Color(0xFF0E7A6E),
    textPrimary = Color(0xFF0E1F1C),
    textSecondary = Color(0xFF44615C),
    textMuted = Color(0xFF7A938E),
)

/** Provides the active [AppColors] down the tree; set by KEKDictionaryTheme. */
val LocalAppColors = staticCompositionLocalOf { DarkColors }

/**
 * Theme-aware screen colors. Reads from [LocalAppColors], so call sites stay
 * exactly the same (`Palette.background`) while automatically following the
 * user's light/dark choice — the same pattern as MaterialTheme.colorScheme.
 */
object Palette {
    val Background: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
    val SurfaceVariant: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceVariant
    val Accent: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.accent
    val AccentSoft: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentSoft
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.textMuted
}
