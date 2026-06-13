package io.pika.app.kekdictionary.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.pika.app.kekdictionary.ui.data.Language

/**
 * Wraps a single [TextToSpeech] engine. Initialization is asynchronous, so
 * [isReady] is observable state — UI that depends on it recomposes once the
 * engine is up.
 */
class TtsController(context: Context) {

    var isReady by mutableStateOf(false)
        private set

    private val tts = TextToSpeech(context.applicationContext) { status ->
        isReady = status == TextToSpeech.SUCCESS
    }

    /** True if the device can pronounce [language] (voice data installed). */
    fun isAvailable(language: Language): Boolean {
        if (!isReady) return false
        return runCatching {
            tts.isLanguageAvailable(language.locale) >= TextToSpeech.LANG_AVAILABLE
        }.getOrDefault(false)
    }

    /** Speaks [text] in [language]. No-op if the engine isn't ready or the
     *  language isn't supported. Returns true if speech started. */
    fun speak(text: String, language: Language): Boolean {
        if (!isReady) return false
        val result = tts.setLanguage(language.locale)
        if (result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return false
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
        return true
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

/** Provides a [TtsController] tied to the composition's lifecycle. */
@Composable
fun rememberTtsController(): TtsController {
    val context = LocalContext.current
    val controller = remember { TtsController(context) }
    DisposableEffect(Unit) {
        onDispose { controller.shutdown() }
    }
    return controller
}
