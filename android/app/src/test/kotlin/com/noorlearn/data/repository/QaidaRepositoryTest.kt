package com.noorlearn.data.repository

import com.noorlearn.domain.model.QaidaChapter
import com.noorlearn.domain.model.QaidaItem
import com.noorlearn.domain.model.generateChapterQuiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QaidaRepositoryTest {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets"),
            File("android/app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory && File(it, "noorani_qaida.json").isFile }
            ?: error("Could not locate src/main/assets/noorani_qaida.json from ${File(".").absolutePath}")
    }

    @Test
    fun `real noorani_qaida json parses all 17 chapters and validates every audio asset`() {
        val assetsDir = resolveAssetsDir()
        val rawJson = File(assetsDir, "noorani_qaida.json").readText()

        val book = parseQaidaBook(rawJson)

        assertEquals(17, book.chapters.size)
        assertEquals((1..17).toList(), book.chapters.map { it.chapterNumber })

        val totalItems = book.chapters.sumOf { it.items.size }
        assertTrue("Expected at least 280 Qaida cards, found $totalItems", totalItems >= 280)

        assertEquals(30, book.chapters[0].items.size)
        assertEquals(24, book.chapters[1].items.size)
        assertEquals(14, book.chapters[2].items.size)

        val seenIds = mutableSetOf<String>()
        book.chapters.forEach { chapter ->
            assertTrue("Chapter ${chapter.chapterNumber} title blank", chapter.title.isNotBlank())
            assertTrue("Chapter ${chapter.chapterNumber} arabicTitle blank", chapter.arabicTitle.isNotBlank())
            assertTrue("Chapter ${chapter.chapterNumber} empty items", chapter.items.isNotEmpty())

            chapter.items.forEach { item ->
                assertTrue("Duplicate item id ${item.id}", seenIds.add(item.id))
                assertTrue("Blank arabic in ${item.id}", item.arabic.isNotBlank())
                assertTrue("Blank transliteration in ${item.id}", item.transliteration.isNotBlank())
                assertTrue("Blank ttsText in ${item.id}", item.ttsText.isNotBlank())

                item.audioAssets.forEach { relPath ->
                    val audioFile = File(assetsDir, relPath)
                    assertTrue("Missing offline MP3 for ${item.id}: ${audioFile.path}", audioFile.isFile && audioFile.length() > 0L)
                }

                if (item.audioAssets.isNotEmpty()) {
                    assertTrue(item.playableMediaUris.all { it.startsWith("asset:///qaida_audio/") })
                    assertTrue(item.isOfflineAudio)
                    assertFalse(item.isRemoteAudio)
                } else if (item.audioUrls.isNotEmpty()) {
                    assertTrue(item.playableMediaUris.all { it.startsWith("https://audio.qurancdn.com/") })
                    assertTrue(item.isRemoteAudio)
                }
            }
        }
    }

    @Test
    fun `generateChapterQuiz builds 5 valid multiple-choice questions with distinct options`() {
        val sampleItems = (1..8).map { idx ->
            QaidaItem(
                id = "item_$idx",
                arabic = "ع$idx",
                transliteration = "Item $idx",
                audioAssets = listOf("qaida_audio/alif.mp3")
            )
        }
        val chapter = QaidaChapter(
            chapterNumber = 1,
            title = "Sample",
            arabicTitle = "الدرس ١",
            items = sampleItems
        )

        val quiz = generateChapterQuiz(chapter, maxQuestions = 5)
        assertEquals(5, quiz.size)
        assertEquals(5, quiz.map { it.target.id }.toSet().size)

        quiz.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.id }.toSet().size)
            assertTrue(q.options.any { it.id == q.target.id })
        }
    }

    @Test
    fun `generateChapterQuiz returns empty list when chapter has fewer than 2 distinct cards`() {
        val tinyChapter = QaidaChapter(
            chapterNumber = 99,
            title = "Tiny",
            arabicTitle = "الدرس",
            items = listOf(QaidaItem(id = "only_one", arabic = "ا", transliteration = "Alif"))
        )

        assertTrue(generateChapterQuiz(tinyChapter).isEmpty())
    }
}
