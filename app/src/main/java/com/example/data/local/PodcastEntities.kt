package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ==================== V4: Podcasts & Islamic Stories + Encyclopedia User Data ====================

@Entity(
    tableName = "podcast_feeds",
    indices = [
        Index(value = ["category"]),
        Index(value = ["language"]),
    ]
)
data class PodcastFeedEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String = "",
    val description: String = "",
    val rssUrl: String,
    val coverUrl: String = "",
    val category: String = "reminders",
    val language: String = "ar",
    val license: String = "Flux RSS officiel / droits réservés à l'auteur",
    val provenance: String = "Flux RSS utilisateur",
    val isKidsSafe: Boolean = false,
    val isCustom: Boolean = true,
    val lastSyncedAt: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "podcast_episodes",
    indices = [
        Index(value = ["feedId"]),
        Index(value = ["category"]),
        Index(value = ["language"]),
        Index(value = ["isFavorite"]),
        Index(value = ["isDownloaded"]),
    ]
)
data class PodcastEpisodeEntity(
    @PrimaryKey val id: String,
    val feedId: String,
    val title: String,
    val description: String = "",
    val author: String = "",
    val category: String = "reminders",
    val contentKind: String = "podcast", // "podcast", "quranic", "documented", "educational"
    val language: String = "ar",
    val audioUrl: String,
    val coverUrl: String = "",
    val durationSec: Int = 0,
    val publishedAt: String = "",
    val transcriptUrl: String = "",
    val transcriptText: String = "",
    val license: String = "Droits réservés à l'éditeur",
    val provenance: String = "",
    val isKidsSafe: Boolean = false,
    val isFavorite: Boolean = false,
    val lastPositionMs: Long = 0L,
    val lastPlayedAt: Long = 0L,
    val isDownloaded: Boolean = false,
    val localPath: String? = null,
    val localSizeBytes: Long = 0L,
    val downloadStatus: String = "IDLE", // "IDLE", "QUEUED", "DOWNLOADING", "PAUSED", "COMPLETED", "ERROR"
    val downloadProgress: Int = 0,
    val errorMessage: String? = null,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "podcast_bookmarks",
    indices = [Index(value = ["episodeId"])]
)
data class PodcastBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val episodeId: String,
    val positionMs: Long,
    val label: String,
    val excerpt: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "encyclopedia_favorites")
data class EncyclopediaFavoriteEntity(
    @PrimaryKey val itemId: String,
    val section: String, // "prophet", "companion", "history", "battle"
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "encyclopedia_notes",
    indices = [Index(value = ["itemId"])]
)
data class EncyclopediaNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val itemId: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "encyclopedia_progress")
data class EncyclopediaProgressEntity(
    @PrimaryKey val itemId: String,
    val section: String,
    val lastSectionIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)
