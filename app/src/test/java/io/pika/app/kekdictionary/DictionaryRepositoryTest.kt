package io.pika.app.kekdictionary

import io.pika.app.kekdictionary.ui.screens.DictionaryRepository
import io.pika.app.kekdictionary.ui.screens.Language
import io.pika.app.kekdictionary.ui.screens.TranslationDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryRepositoryTest {

    private val enToKh = TranslationDirection(Language.ENGLISH, Language.KHMER)
    private val khToKo = TranslationDirection(Language.KHMER, Language.KOREAN)

    @Test
    fun blankQuery_returnsAllEntries() {
        val results = DictionaryRepository.search(enToKh, "")
        assertEquals(DictionaryRepository.entries.size, results.size)
    }

    @Test
    fun englishQuery_findsMatch() {
        val results = DictionaryRepository.search(enToKh, "water")
        assertTrue(results.any { it.khmer == "ទឹក" && it.korean == "물" })
    }

    @Test
    fun englishIsSearchable_inKhmerToKoreanDirection() {
        // Even when translating KH→KO, typing English should still find the word.
        val results = DictionaryRepository.search(khToKo, "hello")
        assertTrue(results.any { it.korean == "안녕하세요" })
    }

    @Test
    fun romanizationQuery_findsMatch() {
        val results = DictionaryRepository.search(khToKo, "orkun")
        assertTrue(results.any { it.english == "Thank you" })
    }

    @Test
    fun noMatch_returnsEmpty() {
        val results = DictionaryRepository.search(enToKh, "zzzzz")
        assertTrue(results.isEmpty())
    }

    @Test
    fun results_areSortedBySourceText() {
        val results = DictionaryRepository.search(enToKh, "")
        val sources = results.map { it.english.lowercase() }
        assertEquals(sources.sorted(), sources)
    }
}
