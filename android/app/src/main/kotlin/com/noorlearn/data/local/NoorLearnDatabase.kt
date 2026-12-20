package com.noorlearn.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.noorlearn.data.local.dao.AyahDao
import com.noorlearn.data.local.dao.AyahTranslationDao
import com.noorlearn.data.local.dao.ChatDao
import com.noorlearn.data.local.dao.RecitationLogDao
import com.noorlearn.data.local.dao.SurahDao
import com.noorlearn.data.local.dao.ReflectionDao
import com.noorlearn.data.local.entity.AyahEntity
import com.noorlearn.data.local.entity.AyahTranslationEntity
import com.noorlearn.data.local.entity.ChatMessageEntity
import com.noorlearn.data.local.entity.RecitationLogEntity
import com.noorlearn.data.local.entity.SurahEntity
import com.noorlearn.data.local.entity.ReflectionEntity

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        AyahTranslationEntity::class,
        ReflectionEntity::class,
        ChatMessageEntity::class,
        RecitationLogEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class NoorLearnDatabase : RoomDatabase() {
    abstract val surahDao: SurahDao
    abstract val ayahDao: AyahDao
    abstract val ayahTranslationDao: AyahTranslationDao
    abstract val reflectionDao: ReflectionDao
    abstract val chatDao: ChatDao
    abstract val recitationLogDao: RecitationLogDao
}
