package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        CollectionEntity::class,
        CollectionItemEntity::class,
        ReadingHistoryEntity::class,
        MemorizationProgressEntity::class,
        DownloadItemEntity::class,
        CorrectionReportEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class RafiqDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun userDataDao(): UserDataDao
    abstract fun downloadDao(): DownloadDao

    companion object {
        @Volatile
        private var INSTANCE: RafiqDatabase? = null

        fun getInstance(context: Context): RafiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RafiqDatabase::class.java,
                    "rafiq_islam.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
