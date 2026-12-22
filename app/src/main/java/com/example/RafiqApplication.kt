package com.example

import android.app.Application
import com.example.ai.IslamicAiAssistant
import com.example.data.library.BookImporter
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LibraryRepository
import com.example.data.repository.QuranRepository
import com.example.service.AudioPlayerController
import com.example.service.PrayerAlarmScheduler

class RafiqApplication : Application() {
    val database: RafiqDatabase by lazy { RafiqDatabase.getInstance(this) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val quranRepository: QuranRepository by lazy {
        QuranRepository(database.quranDao(), database.userDataDao(), database.downloadDao())
    }
    val libraryRepository: LibraryRepository by lazy {
        LibraryRepository(database.libraryDao())
    }
    val bookImporter: BookImporter by lazy { BookImporter(this) }
    val audioController: AudioPlayerController by lazy { AudioPlayerController(this) }
    val aiAssistant: IslamicAiAssistant by lazy { IslamicAiAssistant() }

    override fun onCreate() {
        super.onCreate()
        PrayerAlarmScheduler.ensureChannels(this)
    }
}
