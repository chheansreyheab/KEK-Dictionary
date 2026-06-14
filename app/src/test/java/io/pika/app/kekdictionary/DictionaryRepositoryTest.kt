package io.pika.app.kekdictionary

import io.pika.app.kekdictionary.ui.data.Language
import io.pika.app.kekdictionary.ui.data.TranslationDirection
import io.pika.app.kekdictionary.ui.data.parseDictionary
import io.pika.app.kekdictionary.ui.data.searchEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DictionaryRepositoryTest {

    // The real bundled data. Unit tests run with the module dir as the working
    // directory, so the asset is reachable on disk.
    private val entries = parseDictionary(
        File("src/main/assets/dictionary.json").readText()
    )

    private val enToKh = TranslationDirection(Language.ENGLISH, Language.KHMER)
    private val khToKo = TranslationDirection(Language.KHMER, Language.KOREAN)
    private val khToEn = TranslationDirection(Language.KHMER, Language.ENGLISH)
    private val koToEn = TranslationDirection(Language.KOREAN, Language.ENGLISH)
    private val koToKh = TranslationDirection(Language.KOREAN, Language.KHMER)

    private fun search(direction: TranslationDirection, query: String) =
        searchEntries(entries, direction, query)

    @Test
    fun jsonAsset_parsesEntries() {
        assertTrue("expected words in dictionary.json", entries.isNotEmpty())
    }

    @Test
    fun parseDictionary_readsAllFields() {
        val sample = """
            [{"english":"Water","khmer":"ទឹក","khmerRom":"tœk",
              "korean":"물","koreanRom":"mul","category":"Food"}]
        """.trimIndent()
        val parsed = parseDictionary(sample)
        assertEquals(1, parsed.size)
        assertEquals("ទឹក", parsed[0].khmer)
        assertEquals("물", parsed[0].korean)
        assertEquals("Food", parsed[0].category)
    }

    @Test
    fun khmerToEnglish_findsByKhmerWord() {
        assertTrue(search(khToEn, "ទឹក").any { it.english == "Water" })
    }

    @Test
    fun khmerToEnglish_findsByRomanization() {
        assertTrue(search(khToEn, "orkun").any { it.english == "Thank you" })
    }

    @Test
    fun koreanToEnglish_findsByKoreanWord() {
        assertTrue(search(koToEn, "물").any { it.english == "Water" })
    }

    @Test
    fun koreanToKhmer_findsByRomanization() {
        assertTrue(search(koToKh, "gamsahamnida").any { it.khmer == "អរគុណ" })
    }

    @Test
    fun blankQuery_returnsAllEntries() {
        assertEquals(entries.size, search(enToKh, "").size)
    }

    @Test
    fun englishQuery_findsMatch() {
        assertTrue(search(enToKh, "water").any { it.khmer == "ទឹក" && it.korean == "물" })
    }

    @Test
    fun englishIsSearchable_inKhmerToKoreanDirection() {
        // Even when translating KH→KO, typing English should still find the word.
        assertTrue(search(khToKo, "hello").any { it.korean == "안녕하세요" })
    }

    @Test
    fun romanizationQuery_findsMatch() {
        assertTrue(search(khToKo, "orkun").any { it.english == "Thank you" })
    }

    @Test
    fun noMatch_returnsEmpty() {
        assertTrue(search(enToKh, "zzzzz").isEmpty())
    }

    @Test
    fun results_areSortedBySourceText() {
        val sources = search(enToKh, "").map { it.english.lowercase() }
        assertEquals(sources.sorted(), sources)
    }
}
