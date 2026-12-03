package com.noorlearn.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RawJuzBoundary(
    val index: String = "",
    val verse: String = "",
    val name: String = ""
)

@Serializable
data class RawJuzEntry(
    val index: String = "",
    val start: RawJuzBoundary,
    val end: RawJuzBoundary
)

/**
 * Represents one of the 30 traditional Juz (Para) divisions of the Qur'an,
 * built from `semarketir/quranjson` (`assets/juz_data.json`).
 */
data class QuranJuz(
    val juzNumber: Int,
    val nameEnglish: String,
    val nameArabic: String,
    val startSurahId: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val endSurahId: Int,
    val endSurahName: String,
    val endAyahNumber: Int,
    val totalAyahs: Int,
    val surahCount: Int
)

private val juzJsonDecoder = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

private val JUZ_NAMES: Map<Int, Pair<String, String>> = mapOf(
    1 to ("Alif Laam Meem" to "الجزء ١ • الم"),
    2 to ("Sayaqool" to "الجزء ٢ • سيقول"),
    3 to ("Tilkal Rusul" to "الجزء ٣ • تلك الرسل"),
    4 to ("Lan Tanaloo" to "الجزء ٤ • لن تنالوا"),
    5 to ("Wal-Muhsanat" to "الجزء ٥ • والمحصنات"),
    6 to ("La Yuhibbullahu" to "الجزء ٦ • لا يحب الله"),
    7 to ("Wa Iza Sami'u" to "الجزء ٧ • وإذا سمعوا"),
    8 to ("Wa Law Annana" to "الجزء ٨ • ولو أننا"),
    9 to ("Qalal-Mala'u" to "الجزء ٩ • قال الملأ"),
    10 to ("Wa'lamoo" to "الجزء ١٠ • واعلموا"),
    11 to ("Ya'tadhiroona" to "الجزء ١١ • يعتذرون"),
    12 to ("Wa Ma Min Dabbah" to "الجزء ١٢ • وما من دابة"),
    13 to ("Wa Ma Ubarri'u" to "الجزء ١٣ • وما أبرئ"),
    14 to ("Rubama" to "الجزء ١٤ • ربما"),
    15 to ("Subhanal-Ladhi" to "الجزء ١٥ • سبحان الذي"),
    16 to ("Qal Alam" to "الجزء ١٦ • قال ألم"),
    17 to ("Iqtaraba" to "الجزء ١٧ • اقترب"),
    18 to ("Qad Aflaha" to "الجزء ١٨ • قد أفلح"),
    19 to ("Wa Qalal-Ladheena" to "الجزء ١٩ • وقال الذين"),
    20 to ("Amman Khalaqa" to "الجزء ٢٠ • أمن خلق"),
    21 to ("Utlu Ma Uhiya" to "الجزء ٢١ • اتل ما أوحي"),
    22 to ("Wa Man Yaqnut" to "الجزء ٢٢ • ومن يقنت"),
    23 to ("Wa Ma Liya" to "الجزء ٢٣ • وما لي"),
    24 to ("Faman Azlamu" to "الجزء ٢٤ • فمن أظلم"),
    25 to ("Ilayhi Yuraddu" to "الجزء ٢٥ • إليه يرد"),
    26 to ("Ha Meem" to "الجزء ٢٦ • حم"),
    27 to ("Qala Fama Khatbukum" to "الجزء ٢٧ • قال فما خطبكم"),
    28 to ("Qad Sami'allahu" to "الجزء ٢٨ • قد سمع الله"),
    29 to ("Tabarakal-Ladhi" to "الجزء ٢٩ • تبارك الذي"),
    30 to ("Amma (Juz Amma)" to "الجزء ٣٠ • عمّ")
)

internal fun parseVerseNumber(rawVerse: String): Int =
    rawVerse.removePrefix("verse_").toIntOrNull() ?: 1

internal fun parseJuzCatalog(
    rawJson: String,
    surahs: List<Surah> = emptyList()
): List<QuranJuz> {
    val entries = juzJsonDecoder.decodeFromString<List<RawJuzEntry>>(rawJson)
    val surahMap = surahs.associateBy { it.id }

    return entries.mapNotNull { entry ->
        val juzNum = entry.index.toIntOrNull() ?: return@mapNotNull null
        val startSurahId = entry.start.index.toIntOrNull() ?: return@mapNotNull null
        val endSurahId = entry.end.index.toIntOrNull() ?: return@mapNotNull null
        val startAyah = parseVerseNumber(entry.start.verse)
        val endAyah = parseVerseNumber(entry.end.verse)

        val ayahCount = computeJuzAyahCount(startSurahId, startAyah, endSurahId, endAyah, surahMap)
        val (enTitle, arTitle) = JUZ_NAMES[juzNum] ?: ("Juz $juzNum" to "الجزء $juzNum")

        QuranJuz(
            juzNumber = juzNum,
            nameEnglish = enTitle,
            nameArabic = arTitle,
            startSurahId = startSurahId,
            startSurahName = surahMap[startSurahId]?.nameRoman ?: entry.start.name,
            startAyahNumber = startAyah,
            endSurahId = endSurahId,
            endSurahName = surahMap[endSurahId]?.nameRoman ?: entry.end.name,
            endAyahNumber = endAyah,
            totalAyahs = ayahCount,
            surahCount = (endSurahId - startSurahId + 1).coerceAtLeast(1)
        )
    }.sortedBy { it.juzNumber }
}

private fun computeJuzAyahCount(
    startSurahId: Int,
    startAyah: Int,
    endSurahId: Int,
    endAyah: Int,
    surahMap: Map<Int, Surah>
): Int {
    if (surahMap.isEmpty()) return 0
    if (startSurahId == endSurahId) {
        return (endAyah - startAyah + 1).coerceAtLeast(0)
    }
    var sum = 0
    val firstTotal = surahMap[startSurahId]?.totalAyah ?: return 0
    sum += (firstTotal - startAyah + 1).coerceAtLeast(0)
    for (sid in (startSurahId + 1) until endSurahId) {
        sum += surahMap[sid]?.totalAyah ?: return 0
    }
    sum += endAyah.coerceAtLeast(0)
    return sum
}
