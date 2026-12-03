package com.noorlearn.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.noorlearn.data.local.NoorLearnDatabase
import com.noorlearn.data.local.dao.AyahDao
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
        .addMigrations(MIGRATION_6_7)
        .fallbackToDestructiveMigrationFrom(1, 2, 3, 4, 5)
        .build()
    }

    @Provides
    fun provideSurahDao(db: NoorLearnDatabase): SurahDao = db.surahDao

    @Provides
    fun provideAyahDao(db: NoorLearnDatabase): AyahDao = db.ayahDao

    @Provides
    fun provideReflectionDao(db: NoorLearnDatabase): ReflectionDao = db.reflectionDao
}
