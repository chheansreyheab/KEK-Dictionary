package io.pika.app.kekdictionary.ui.data

import java.util.Locale

/**
 * The three languages this dictionary bridges.
 * [nativeName] is shown to the user in each language's own script.
 * [locale] is used by text-to-speech to pronounce the word.
 */
enum class Language(val displayName: String, val nativeName: String, val locale: Locale) {
    ENGLISH("English", "English", Locale.ENGLISH),
    KHMER("Khmer", "ខ្មែរ", Locale("km", "KH")),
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

        // --- Phrases (everyday practice sentences) ---
        DictionaryEntry("How are you?", "តើអ្នកសុខសប្បាយទេ?", "tae neak sok sabbay te?", "어떻게 지내세요?", "eotteoke jinaeseyo?", "Phrases"),
        DictionaryEntry("What is your name?", "តើអ្នកឈ្មោះអ្វី?", "tae neak chhmuah avey?", "이름이 뭐예요?", "ireumi mwoyeyo?", "Phrases"),
        DictionaryEntry("Nice to meet you", "រីករាយដែលបានជួប", "rikreay del ban chuop", "만나서 반가워요", "mannaseo bangawoyo", "Phrases"),
        DictionaryEntry("I don't understand", "ខ្ញុំមិនយល់ទេ", "khnhom min yol te", "이해가 안 돼요", "ihaega an dwaeyo", "Phrases"),
        DictionaryEntry("How much is this?", "នេះថ្លៃប៉ុន្មាន?", "nih thlai ponmaan?", "이거 얼마예요?", "igeo eolmayeyo?", "Phrases"),
        DictionaryEntry("Where is the toilet?", "បង្គន់នៅឯណា?", "bangkon nov ae naa?", "화장실이 어디예요?", "hwajangsiri eodiyeyo?", "Phrases"),
        DictionaryEntry("I'm hungry", "ខ្ញុំឃ្លាន", "khnhom khlean", "배고파요", "baegopayo", "Phrases"),
        DictionaryEntry("Can you help me?", "តើអ្នកអាចជួយខ្ញុំបានទេ?", "tae neak ach chuoy khnhom ban te?", "도와주실 수 있어요?", "dowajusil su isseoyo?", "Phrases"),
        DictionaryEntry("I love you", "ខ្ញុំស្រឡាញ់អ្នក", "khnhom sralanh neak", "사랑해요", "saranghaeyo", "Phrases"),
        DictionaryEntry("Happy birthday", "រីករាយថ្ងៃកំណើត", "rikreay thngai kamnaet", "생일 축하해요", "saengil chukahaeyo", "Phrases"),
        DictionaryEntry("Good luck", "សំណាងល្អ", "samnang lʼɑɑ", "행운을 빌어요", "haenguneul bireoyo", "Phrases"),
        DictionaryEntry("See you again", "ជួបគ្នាម្តងទៀត", "chuop knea mdong tiet", "또 만나요", "tto mannayo", "Phrases"),

        // --- Idioms (idiomatic expressions & their equivalents) ---
        DictionaryEntry("Piece of cake", "ងាយស្រួលណាស់", "ngeay sruol nas", "식은 죽 먹기", "sigeun juk meokgi", "Idioms"),
        DictionaryEntry("Once in a blue moon", "យូរៗម្តង", "yu yu mdong", "가뭄에 콩 나듯", "gamume kong nadeut", "Idioms"),
        DictionaryEntry("Like father, like son", "ឪពុកយ៉ាងណាកូនយ៉ាងនោះ", "ovpuk yang naa kon yang nuh", "부전자전", "bujeonjajeon", "Idioms"),
        DictionaryEntry("Kill two birds with one stone", "បាញ់សត្វពីរនឹងព្រួញមួយ", "banh sat pii nɨng pruonh muoy", "일석이조", "ilseogijo", "Idioms"),
        DictionaryEntry("Better late than never", "យឺតប្រសើរជាងគ្មាន", "yʉt prɑsaer cheang kmean", "늦어도 안 하는 것보다 낫다", "neujeodo an haneun geotboda natda", "Idioms"),
        DictionaryEntry("Easier said than done", "និយាយងាយជាងធ្វើ", "niyeay ngeay cheang thvoe", "말이 쉽지", "mari swipji", "Idioms"),
        DictionaryEntry("No pain, no gain", "គ្មានឈឺគ្មានបាន", "kmean chhɨ kmean ban", "고생 끝에 낙이 온다", "gosaeng kkeute nagi onda", "Idioms"),
        DictionaryEntry("Practice makes perfect", "ការហ្វឹកហាត់ធ្វើឱ្យពូកែ", "ka fɨk hat thvoe oy puke", "연습이 완벽을 만든다", "yeonseubi wanbyeogeul mandeunda", "Idioms"),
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
