package com.noorlearn.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.noorlearn.data.local.NoorLearnDatabase
import com.noorlearn.data.local.dao.AyahDao
import com.noorlearn.data.local.dao.AyahTranslationDao
import com.noorlearn.data.local.dao.ChatDao
import com.noorlearn.data.local.dao.RecitationLogDao
import com.noorlearn.data.local.dao.SurahDao
import com.noorlearn.data.local.dao.ReflectionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `reflections` (
                    `id` TEXT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `content` TEXT NOT NULL,
                    `date` TEXT NOT NULL,
                    `linkedAyahId` INTEGER,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `ayah_translations` (
                    `surahId` INTEGER NOT NULL,
                    `ayahNumber` INTEGER NOT NULL,
                    `languageCode` TEXT NOT NULL,
                    `translatedText` TEXT NOT NULL,
                    PRIMARY KEY(`surahId`, `ayahNumber`, `languageCode`)
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `chat_messages` (
                    `id` TEXT NOT NULL,
                    `role` TEXT NOT NULL,
                    `content` TEXT NOT NULL,
                    `timestamp` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `recitation_logs` (
                    `id` TEXT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `surahId` INTEGER NOT NULL,
                    `ayahId` INTEGER NOT NULL,
                    `transcribedText` TEXT NOT NULL,
                    `accuracyScore` REAL NOT NULL,
                    `feedbackText` TEXT,
                    `timestamp` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideRoomDatabase(
        @ApplicationContext context: Context
    ): NoorLearnDatabase {
        return Room.databaseBuilder(
            context,
            NoorLearnDatabase::class.java,
            "noorlearn_db"
        )
        .addMigrations(MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
        .fallbackToDestructiveMigrationFrom(1, 2, 3, 4, 5)
        .build()
    }

    @Provides
    fun provideSurahDao(db: NoorLearnDatabase): SurahDao = db.surahDao

    @Provides
    fun provideAyahDao(db: NoorLearnDatabase): AyahDao = db.ayahDao

    @Provides
    fun provideReflectionDao(db: NoorLearnDatabase): ReflectionDao = db.reflectionDao

    @Provides
    fun provideAyahTranslationDao(db: NoorLearnDatabase): AyahTranslationDao = db.ayahTranslationDao

    @Provides
    fun provideChatDao(db: NoorLearnDatabase): ChatDao = db.chatDao

    @Provides
    fun provideRecitationLogDao(db: NoorLearnDatabase): RecitationLogDao = db.recitationLogDao
}
