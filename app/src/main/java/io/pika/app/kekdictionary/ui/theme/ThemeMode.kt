package io.pika.app.kekdictionary.ui.theme

import android.content.Context

/** How the app decides between light and dark colors. */
enum class ThemeMode(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

/** Lightweight SharedPreferences-backed store for the user's theme choice. */
object ThemePreferences {
    private const val PREFS = "kek_settings"
    private const val KEY_THEME = "theme_mode"

    fun load(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ThemeMode.fromName(prefs.getString(KEY_THEME, null))
    }

    fun save(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.name)
            .apply()
    }
}
