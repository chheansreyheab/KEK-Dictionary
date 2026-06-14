package io.pika.app.kekdictionary.ui.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.util.Locale

/**
 * The three languages this dictionary bridges.
 * [nativeName] is shown to the user in each language's own script.
 * [locale] is used by text-to-speech to pronounce the word.
 */
enum class Language(val displayName: String, val nativeName: String, val locale: Locale) {
    ENGLISH("English", "English", Locale.ENGLISH),
    KHMER("Khmer", "ខ្មែរ", Locale.forLanguageTag("km-KH")),
    KOREAN("Korean", "한국어", Locale.KOREAN)
}

/**
 * A supported lookup direction. The app translates from [source] into [target].
 */
data class TranslationDirection(val source: Language, val target: Language) {
    val label: String get() = "${source.displayName} → ${target.displayName}"
    val shortLabel: String get() = "${source.nativeName} → ${target.nativeName}"
}

/** All six directions across the three languages (fully bidirectional). */
val translationDirections = listOf(
    TranslationDirection(Language.ENGLISH, Language.KHMER),
    TranslationDirection(Language.ENGLISH, Language.KOREAN),
    TranslationDirection(Language.KHMER, Language.KOREAN),
    TranslationDirection(Language.KHMER, Language.ENGLISH),
    TranslationDirection(Language.KOREAN, Language.ENGLISH),
    TranslationDirection(Language.KOREAN, Language.KHMER),
)

/**
 * A single word/phrase with its rendering in all three languages plus a
 * romanization for the non-Latin scripts to help with pronunciation.
 *
 * Backed by `assets/dictionary.json` — the JSON object keys must match these
 * property names exactly. To add a word, append an object to that file; no
 * code change is needed.
 */
/**
 * An additional meaning of a headword (e.g. "book" the object vs. "to book" a
 * room). Each sense carries its own part of speech and translations. Any
 * language field may be empty if a translation isn't provided.
 */
@Serializable
data class Sense(
    val pos: String = "",
    val english: String = "",
    val khmer: String = "",
    val khmerRom: String = "",
    val korean: String = "",
    val koreanRom: String = "",
) {
    fun text(lang: Language): String = when (lang) {
        Language.ENGLISH -> english
        Language.KHMER -> khmer
        Language.KOREAN -> korean
    }

    fun romanization(lang: Language): String = when (lang) {
        Language.ENGLISH -> ""
        Language.KHMER -> khmerRom
        Language.KOREAN -> koreanRom
    }
}

@Serializable
data class DictionaryEntry(
    val english: String,
    val khmer: String,
    val khmerRom: String,
    val korean: String,
    val koreanRom: String,
    val category: String,
    /** Part of speech of the primary meaning, e.g. "noun", "verb". Optional. */
    val pos: String = "",
    /** IPA pronunciation of the English word, e.g. "ˈwɔːtər". Optional. */
    val ipa: String = "",
    /** Extra meanings beyond the primary one. Optional. */
    val senses: List<Sense> = emptyList(),
) {
    fun text(lang: Language): String = when (lang) {
        Language.ENGLISH -> english
        Language.KHMER -> khmer
        Language.KOREAN -> korean
    }

    /** Latin-script pronunciation guide for the given language ("" for English). */
    fun romanization(lang: Language): String = when (lang) {
        Language.ENGLISH -> ""
        Language.KHMER -> khmerRom
        Language.KOREAN -> koreanRom
    }

    /**
     * Pronunciation shown next to the headword: IPA for English, romanization
     * for Khmer/Korean. May be empty if not available.
     */
    fun pronunciation(lang: Language): String = when (lang) {
        Language.ENGLISH -> ipa
        Language.KHMER -> khmerRom
        Language.KOREAN -> koreanRom
    }
}

private val jsonFormat = Json { ignoreUnknownKeys = true }

/** Parses the dictionary JSON (a top-level array of entries). Pure — unit-testable. */
fun parseDictionary(jsonText: String): List<DictionaryEntry> =
    jsonFormat.decodeFromString(ListSerializer(DictionaryEntry.serializer()), jsonText)

/**
 * Returns entries for [direction] whose source word (text or romanization)
 * matches [query]. A blank query returns the full list, sorted by the source
 * word. English is always searchable too, so e.g. typing "water" works in
 * every direction.
 */
fun searchEntries(
    entries: List<DictionaryEntry>,
    direction: TranslationDirection,
    query: String,
): List<DictionaryEntry> {
    val q = query.trim().lowercase()
    val result = if (q.isEmpty()) {
        entries
    } else {
        entries.filter { entry ->
            entry.text(direction.source).lowercase().contains(q) ||
                entry.romanization(direction.source).lowercase().contains(q) ||
                entry.english.lowercase().contains(q)
        }
    }
    return result.sortedBy { it.text(direction.source).lowercase() }
}

/**
 * Loads the bundled dictionary from `assets/dictionary.json` and serves
 * lookups. Call [load] once at app startup before the UI reads [entries].
 */
object DictionaryRepository {

    private const val ASSET_NAME = "dictionary.json"

    private var cached: List<DictionaryEntry> = emptyList()

    val entries: List<DictionaryEntry> get() = cached
    val categories: List<String> get() = cached.map { it.category }.distinct()

    /** Loads the dictionary, preferring a cloud-updated copy. No-op if loaded. */
    fun load(context: Context) {
        if (cached.isNotEmpty()) return
        reload(context)
    }

    /**
     * (Re)reads the dictionary from disk. Prefers the cloud-cached copy from
     * [RemoteDictionary]; falls back to the bundled asset if the cache is
     * missing or corrupt, so the app always has valid data.
     */
    fun reload(context: Context) {
        val cachedJson = RemoteDictionary.cachedJson(context)
        cached = cachedJson
            ?.let { runCatching { parseDictionary(it) }.getOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: parseDictionary(bundledJson(context))
    }

    private fun bundledJson(context: Context): String =
        context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }

    fun search(direction: TranslationDirection, query: String): List<DictionaryEntry> =
        searchEntries(cached, direction, query)
}
