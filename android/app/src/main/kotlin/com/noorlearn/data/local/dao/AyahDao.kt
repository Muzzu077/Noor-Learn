package com.noorlearn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.noorlearn.data.local.entity.AyahEntity

@Dao
interface AyahDao {
    @Query("SELECT * FROM ayahs WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    suspend fun getAyahsBySurah(surahId: Int): List<AyahEntity>

    @Query(
        """
        SELECT * FROM ayahs
        WHERE (surahId * 1000 + ayahNumber) BETWEEN (:startSurahId * 1000 + :startAyah) AND (:endSurahId * 1000 + :endAyah)
        ORDER BY surahId ASC, ayahNumber ASC
        """
    )
    suspend fun getAyahsInRange(
        startSurahId: Int,
        startAyah: Int,
        endSurahId: Int,
        endAyah: Int
    ): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)
}
