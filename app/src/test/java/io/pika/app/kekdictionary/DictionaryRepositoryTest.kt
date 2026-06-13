package io.pika.app.kekdictionary

import io.pika.app.kekdictionary.ui.data.DictionaryRepository
import io.pika.app.kekdictionary.ui.data.Language
import io.pika.app.kekdictionary.ui.data.TranslationDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryRepositoryTest {

    private val enToKh = TranslationDirection(Language.ENGLISH, Language.KHMER)
    private val khToKo = TranslationDirection(Language.KHMER, Language.KOREAN)
    private val khToEn = TranslationDirection(Language.KHMER, Language.ENGLISH)

    @Test
    fun khmerToEnglish_findsByKhmerWord() {
        val results = DictionaryRepository.search(khToEn, "ទឹក")
        assertTrue(results.any { it.english == "Water" })
    }

    @Test
    fun khmerToEnglish_findsByRomanization() {
        val results = DictionaryRepository.search(khToEn, "orkun")
        assertTrue(results.any { it.english == "Thank you" })
    }

    private val koToEn = TranslationDirection(Language.KOREAN, Language.ENGLISH)
    private val koToKh = TranslationDirection(Language.KOREAN, Language.KHMER)

    @Test
    fun koreanToEnglish_findsByKoreanWord() {
        val results = DictionaryRepository.search(koToEn, "물")
        assertTrue(results.any { it.english == "Water" })
    }

    @Test
    fun koreanToKhmer_findsByRomanization() {
        val results = DictionaryRepository.search(koToKh, "gamsahamnida")
        assertTrue(results.any { it.khmer == "អរគុណ" })
    }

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
