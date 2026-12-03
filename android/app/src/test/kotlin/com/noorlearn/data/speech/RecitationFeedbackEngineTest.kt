package com.noorlearn.data.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecitationFeedbackEngineTest {

    @Test
    fun `normalize preserves jeem and hamza while stripping harakat and stop marks`() {
        val reference = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ"
        val spoken = "بسم الله الرحمن الرحيم"
        assertEquals(
            RecitationFeedbackEngine.normalize(spoken),
            RecitationFeedbackEngine.normalize(reference)
        )

        val jeemWord = "وَجَعَلْنَا"
        assertTrue(RecitationFeedbackEngine.normalize(jeemWord).contains('ج'))

        val hamzaWord = "ٱلسَّمَآءِ ۗ"
        assertEquals("السماء", RecitationFeedbackEngine.normalize(hamzaWord))
    }

    @Test
    fun `analyzeRecitation scores perfect match at 100 and keeps jeem words accurate`() {
        val ref = "إِذَا جَآءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ"
        val spoken = "اذا جاء نصر الله والفتح"
        val (aligned, score) = RecitationFeedbackEngine.analyzeRecitation(ref, spoken)

        assertEquals(100f, score, 0.01f)
        assertTrue(aligned.all { it.status == WordStatus.CORRECT })
    }

    @Test
    fun `analyzeRecitation marks skipped and incorrect words accurately`() {
        val ref = "قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        val spoken = "قل الله احد"
        val (aligned, score) = RecitationFeedbackEngine.analyzeRecitation(ref, spoken)

        assertEquals(4, aligned.size)
        assertEquals(WordStatus.CORRECT, aligned[0].status)
        assertEquals(WordStatus.SKIPPED, aligned[1].status)
        assertEquals(WordStatus.CORRECT, aligned[2].status)
        assertEquals(WordStatus.CORRECT, aligned[3].status)
        assertEquals(75f, score, 0.01f)
    }
}
