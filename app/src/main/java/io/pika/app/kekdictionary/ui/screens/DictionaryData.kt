package io.pika.app.kekdictionary.ui.screens

/**
 * The three languages this dictionary bridges.
 * [nativeName] is shown to the user in each language's own script.
 */
enum class Language(val displayName: String, val nativeName: String) {
    ENGLISH("English", "English"),
    KHMER("Khmer", "ខ្មែរ"),
    KOREAN("Korean", "한국어")
}

/**
 * A supported lookup direction. The app translates from [source] into [target].
 */
data class TranslationDirection(val source: Language, val target: Language) {
    val label: String get() = "${source.displayName} → ${target.displayName}"
    val shortLabel: String get() = "${source.nativeName} → ${target.nativeName}"
}

/** The three directions requested: EN→KH, EN→KO, KH→KO. */
val translationDirections = listOf(
    TranslationDirection(Language.ENGLISH, Language.KHMER),
    TranslationDirection(Language.ENGLISH, Language.KOREAN),
    TranslationDirection(Language.KHMER, Language.KOREAN),
)

/**
 * A single word/phrase with its rendering in all three languages plus a
 * romanization for the non-Latin scripts to help with pronunciation.
 */
data class DictionaryEntry(
    val english: String,
    val khmer: String,
    val khmerRom: String,
    val korean: String,
    val koreanRom: String,
    val category: String,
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
}

/**
 * In-memory dictionary. A curated starter set of the most common everyday
 * words and phrases, grouped by [DictionaryEntry.category].
 */
object DictionaryRepository {

    val entries: List<DictionaryEntry> = listOf(
        // --- Greetings & courtesy ---
        DictionaryEntry("Hello", "សួស្តី", "suostei", "안녕하세요", "annyeonghaseyo", "Greetings"),
        DictionaryEntry("Goodbye", "លាហើយ", "lia haey", "안녕히 가세요", "annyeonghi gaseyo", "Greetings"),
        DictionaryEntry("Thank you", "អរគុណ", "orkun", "감사합니다", "gamsahamnida", "Greetings"),
        DictionaryEntry("Sorry", "សុំទោស", "som tos", "죄송합니다", "joesonghamnida", "Greetings"),
        DictionaryEntry("Please", "សូម", "som", "주세요", "juseyo", "Greetings"),
        DictionaryEntry("Yes", "បាទ/ចាស", "baat / chaa", "네", "ne", "Greetings"),
        DictionaryEntry("No", "ទេ", "te", "아니요", "aniyo", "Greetings"),
        DictionaryEntry("Excuse me", "សុំទោសបង", "som tos bong", "실례합니다", "sillyehamnida", "Greetings"),
        DictionaryEntry("Welcome", "សូមស្វាគមន៍", "som svakum", "환영합니다", "hwanyeonghamnida", "Greetings"),

        // --- People & family ---
        DictionaryEntry("Mother", "ម្តាយ", "mdaay", "어머니", "eomeoni", "People"),
        DictionaryEntry("Father", "ឪពុក", "ovpuk", "아버지", "abeoji", "People"),
        DictionaryEntry("Friend", "មិត្ត", "mɨt", "친구", "chingu", "People"),
        DictionaryEntry("Man", "បុរស", "boroh", "남자", "namja", "People"),
        DictionaryEntry("Woman", "ស្ត្រី", "strei", "여자", "yeoja", "People"),
        DictionaryEntry("Child", "ក្មេង", "kmeng", "아이", "ai", "People"),
        DictionaryEntry("Teacher", "គ្រូ", "kru", "선생님", "seonsaengnim", "People"),
        DictionaryEntry("Student", "សិស្ស", "səh", "학생", "haksaeng", "People"),
        DictionaryEntry("Name", "ឈ្មោះ", "chhmuah", "이름", "ireum", "People"),

        // --- Food & drink ---
        DictionaryEntry("Water", "ទឹក", "tœk", "물", "mul", "Food"),
        DictionaryEntry("Rice", "បាយ", "bay", "밥", "bap", "Food"),
        DictionaryEntry("Food", "អាហារ", "ahar", "음식", "eumsik", "Food"),
        DictionaryEntry("Coffee", "កាហ្វេ", "kafe", "커피", "keopi", "Food"),
        DictionaryEntry("Tea", "តែ", "tae", "차", "cha", "Food"),
        DictionaryEntry("Egg", "ពង", "pong", "계란", "gyeran", "Food"),
        DictionaryEntry("Chicken", "មាន់", "moan", "닭", "dak", "Food"),
        DictionaryEntry("Fish", "ត្រី", "trei", "생선", "saengseon", "Food"),
        DictionaryEntry("Delicious", "ឆ្ងាញ់", "chhnganh", "맛있다", "masitda", "Food"),
        DictionaryEntry("Eat", "ញ៉ាំ", "nyam", "먹다", "meokda", "Food"),
        DictionaryEntry("Drink", "ផឹក", "phœk", "마시다", "masida", "Food"),

        // --- Numbers ---
        DictionaryEntry("One", "មួយ", "muoy", "하나", "hana", "Numbers"),
        DictionaryEntry("Two", "ពីរ", "pii", "둘", "dul", "Numbers"),
        DictionaryEntry("Three", "បី", "bei", "셋", "set", "Numbers"),
        DictionaryEntry("Four", "បួន", "buon", "넷", "net", "Numbers"),
        DictionaryEntry("Five", "ប្រាំ", "pram", "다섯", "daseot", "Numbers"),
        DictionaryEntry("Six", "ប្រាំមួយ", "pram muoy", "여섯", "yeoseot", "Numbers"),
        DictionaryEntry("Seven", "ប្រាំពីរ", "pram pii", "일곱", "ilgop", "Numbers"),
        DictionaryEntry("Eight", "ប្រាំបី", "pram bei", "여덟", "yeodeol", "Numbers"),
        DictionaryEntry("Nine", "ប្រាំបួន", "pram buon", "아홉", "ahop", "Numbers"),
        DictionaryEntry("Ten", "ដប់", "dop", "열", "yeol", "Numbers"),

        // --- Time ---
        DictionaryEntry("Today", "ថ្ងៃនេះ", "thngai nih", "오늘", "oneul", "Time"),
        DictionaryEntry("Tomorrow", "ថ្ងៃស្អែក", "thngai sʼaek", "내일", "naeil", "Time"),
        DictionaryEntry("Yesterday", "ម្សិលមិញ", "msel minh", "어제", "eoje", "Time"),
        DictionaryEntry("Day", "ថ្ងៃ", "thngai", "날", "nal", "Time"),
        DictionaryEntry("Night", "យប់", "yup", "밤", "bam", "Time"),
        DictionaryEntry("Morning", "ព្រឹក", "prɨk", "아침", "achim", "Time"),
        DictionaryEntry("Evening", "ល្ងាច", "lngeac", "저녁", "jeonyeok", "Time"),
        DictionaryEntry("Time", "ពេលវេលា", "pel vela", "시간", "sigan", "Time"),

        // --- Places & travel ---
        DictionaryEntry("House", "ផ្ទះ", "phteah", "집", "jip", "Places"),
        DictionaryEntry("School", "សាលា", "sala", "학교", "hakgyo", "Places"),
        DictionaryEntry("Market", "ផ្សារ", "phsar", "시장", "sijang", "Places"),
        DictionaryEntry("Hospital", "មន្ទីរពេទ្យ", "montir pet", "병원", "byeongwon", "Places"),
        DictionaryEntry("Hotel", "សណ្ឋាគារ", "santhakea", "호텔", "hotel", "Places"),
        DictionaryEntry("Airport", "ព្រលានយន្តហោះ", "prolean yon thaoh", "공항", "gonghang", "Places"),
        DictionaryEntry("Toilet", "បង្គន់", "bangkon", "화장실", "hwajangsil", "Places"),
        DictionaryEntry("Country", "ប្រទេស", "prɑteh", "나라", "nara", "Places"),
        DictionaryEntry("Car", "ឡាន", "laan", "자동차", "jadongcha", "Places"),

        // --- Common words & verbs ---
        DictionaryEntry("Love", "ស្រឡាញ់", "sralanh", "사랑", "sarang", "Common"),
        DictionaryEntry("Good", "ល្អ", "lʼɑɑ", "좋다", "jota", "Common"),
        DictionaryEntry("Bad", "អាក្រក់", "akrok", "나쁘다", "nappeuda", "Common"),
        DictionaryEntry("Big", "ធំ", "thom", "크다", "keuda", "Common"),
        DictionaryEntry("Small", "តូច", "touch", "작다", "jakda", "Common"),
        DictionaryEntry("Hot", "ក្តៅ", "kdav", "뜨겁다", "tteugeopda", "Common"),
        DictionaryEntry("Cold", "ត្រជាក់", "trojeak", "차갑다", "chagapda", "Common"),
        DictionaryEntry("Happy", "សប្បាយ", "sabbay", "행복하다", "haengbokhada", "Common"),
        DictionaryEntry("Beautiful", "ស្អាត", "sʼaat", "아름답다", "areumdapda", "Common"),
        DictionaryEntry("Money", "លុយ", "luy", "돈", "don", "Common"),
        DictionaryEntry("Book", "សៀវភៅ", "siev phov", "책", "chaek", "Common"),
        DictionaryEntry("Work", "ការងារ", "kangea", "일", "il", "Common"),
        DictionaryEntry("Go", "ទៅ", "tɨv", "가다", "gada", "Common"),
        DictionaryEntry("Come", "មក", "mɔɔk", "오다", "oda", "Common"),
        DictionaryEntry("Sleep", "គេង", "keng", "자다", "jada", "Common"),
        DictionaryEntry("Help", "ជួយ", "chuoy", "돕다", "dopda", "Common"),
        DictionaryEntry("Where", "ឯណា", "ae naa", "어디", "eodi", "Common"),
        DictionaryEntry("How much", "ប៉ុន្មាន", "ponmaan", "얼마", "eolma", "Common"),
        DictionaryEntry("Dog", "ឆ្កែ", "chhkae", "개", "gae", "Common"),
        DictionaryEntry("Cat", "ឆ្មា", "chhma", "고양이", "goyangi", "Common"),
    )

    val categories: List<String> = entries.map { it.category }.distinct()

    /**
     * Returns entries for [direction] whose source word (text or romanization)
     * matches [query]. A blank query returns the full list. English is always
     * searchable too, so e.g. typing "water" works in every direction.
     */
    fun search(direction: TranslationDirection, query: String): List<DictionaryEntry> {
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
}
