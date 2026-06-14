package io.pika.app.kekdictionary.ui.data

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lets the word list be updated from the cloud without shipping a new app
 * version. Point [REMOTE_URL] at a `dictionary.json` hosted on Firebase
 * Storage (or any HTTPS host) — the file must use the same shape as the
 * bundled `assets/dictionary.json` (a top-level array of entries).
 *
 * How it fits together:
 *  - The bundled asset is always the offline default (works with no network).
 *  - [refresh] downloads the remote file in the background, validates it, and
 *    saves it to the app's private storage.
 *  - On the next launch [DictionaryRepository.load] prefers that cached copy.
 *
 * No Firebase SDK is required: Storage download URLs are plain HTTPS.
 */
object RemoteDictionary {

    /** TODO: paste your Firebase Storage download URL here. Blank = disabled. */
    const val REMOTE_URL: String = ""

    private const val CACHE_FILE = "dictionary_cache.json"
    private const val TIMEOUT_MS = 10_000

    private fun cacheFile(context: Context) = File(context.filesDir, CACHE_FILE)

    /** The cached JSON text if a previous download succeeded, else null. */
    fun cachedJson(context: Context): String? {
        val file = cacheFile(context)
        return if (file.exists()) runCatching { file.readText() }.getOrNull() else null
    }

    /**
     * Blocking download → validate → atomic cache write. Safe to call off the
     * main thread. Returns true only if a valid, non-empty update was saved.
     */
    fun refresh(context: Context): Boolean {
        if (REMOTE_URL.isBlank()) return false
        return runCatching {
            val connection = (URL(REMOTE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }
            val text = connection.inputStream.bufferedReader().use { it.readText() }

            // Validate before replacing the cache so a bad file can't break the app.
            if (parseDictionary(text).isEmpty()) return false

            val tmp = File(context.filesDir, "$CACHE_FILE.tmp")
            tmp.writeText(text)
            tmp.renameTo(cacheFile(context))
            true
        }.getOrDefault(false)
    }
}
