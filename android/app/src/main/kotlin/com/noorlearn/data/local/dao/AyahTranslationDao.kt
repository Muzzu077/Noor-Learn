package com.noorlearn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.noorlearn.data.local.entity.AyahTranslationEntity

@Dao
interface AyahTranslationDao {
    @Query(
        "SELECT * FROM ayah_translations WHERE surahId = :surahId AND languageCode = :languageCode ORDER BY ayahNumber ASC"
    )
    suspend fun getTranslationsBySurah(
        surahId: Int,
        languageCode: String
    ): List<AyahTranslationEntity>

    @Query(
        """
        SELECT * FROM ayah_translations
        WHERE languageCode = :languageCode
          AND (surahId * 1000 + ayahNumber) BETWEEN (:startSurahId * 1000 + :startAyah) AND (:endSurahId * 1000 + :endAyah)
        ORDER BY surahId ASC, ayahNumber ASC
        """
    )
    suspend fun getTranslationsInRange(
        languageCode: String,
        startSurahId: Int,
        startAyah: Int,
        endSurahId: Int,
        endAyah: Int
    ): List<AyahTranslationEntity>

    @Query("SELECT COUNT(*) FROM ayah_translations WHERE languageCode = :languageCode")
    suspend fun countByLanguage(languageCode: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(translations: List<AyahTranslationEntity>)
}
