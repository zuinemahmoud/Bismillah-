package com.example.data.repository

import com.example.data.catalog.LibraryCatalog
import com.example.data.local.ChapterHeader
import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.LibraryChapterEntity
import com.example.data.local.LibraryDao
import com.example.data.local.LibraryProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class LibraryRepository(private val libraryDao: LibraryDao) {

    val books: Flow<List<LibraryBookEntity>> = libraryDao.observeAllBooks()
    val allProgress: Flow<List<LibraryProgressEntity>> = libraryDao.observeAllProgress()
    val totalLibraryBytes: Flow<Long> = libraryDao.observeLibraryBytesUsed()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (libraryDao.countBooks() == 0) {
            libraryDao.upsertBooks(LibraryCatalog.seedBooks())
            libraryDao.upsertChapters(LibraryCatalog.seedChapters())
        } else {
            // Non-destructively insert any newly added bundled reference metadata & chapters without overwriting user favorites/imports
            val bundled = LibraryCatalog.seedBooks()
            val chaptersByBook = LibraryCatalog.seedChapters().groupBy { it.bookId }
            bundled.forEach { b ->
                if (libraryDao.getBook(b.id) == null) {
                    libraryDao.upsertBook(b)
                }
                val bookChapters = chaptersByBook[b.id]
                if (!bookChapters.isNullOrEmpty() && libraryDao.getChapter(b.id, 0) == null) {
                    libraryDao.upsertChapters(bookChapters)
                }
            }
        }
    }

    suspend fun getBook(id: String): LibraryBookEntity? = withContext(Dispatchers.IO) {
        libraryDao.getBook(id)
    }

    suspend fun getChapterHeaders(bookId: String): List<ChapterHeader> = withContext(Dispatchers.IO) {
        libraryDao.getChapterHeaders(bookId)
    }

    suspend fun getChapter(bookId: String, chapterIndex: Int): LibraryChapterEntity? = withContext(Dispatchers.IO) {
        libraryDao.getChapter(bookId, chapterIndex)
    }

    suspend fun searchInBook(bookId: String, query: String): List<LibraryChapterEntity> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isBlank()) emptyList() else libraryDao.searchInBook(bookId, q)
    }

    suspend fun searchAllChapters(query: String): List<LibraryChapterEntity> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 3) emptyList() else libraryDao.searchAllChapters(q)
    }

    suspend fun toggleFavorite(bookId: String, favorite: Boolean) = withContext(Dispatchers.IO) {
        libraryDao.setFavorite(bookId, favorite)
    }

    fun observeBookmarksForBook(bookId: String): Flow<List<LibraryBookmarkEntity>> =
        libraryDao.observeBookmarksForBook(bookId)

    suspend fun addBookmark(bookId: String, chapterIndex: Int, pageIndex: Int, label: String, excerpt: String) =
        withContext(Dispatchers.IO) {
            libraryDao.insertBookmark(
                LibraryBookmarkEntity(
                    bookId = bookId,
                    chapterIndex = chapterIndex,
                    pageIndex = pageIndex,
                    label = label.ifBlank { "Signet ch. ${chapterIndex + 1}" },
                    excerpt = excerpt.take(180)
                )
            )
        }

    suspend fun deleteBookmark(id: Long) = withContext(Dispatchers.IO) {
        libraryDao.deleteBookmark(id)
    }

    suspend fun getProgress(bookId: String): LibraryProgressEntity? = withContext(Dispatchers.IO) {
        libraryDao.getProgress(bookId)
    }

    suspend fun saveProgress(bookId: String, chapterIndex: Int, pageIndex: Int, scrollOffset: Int = 0, addSeconds: Long = 0L) =
        withContext(Dispatchers.IO) {
            val prev = libraryDao.getProgress(bookId)
            libraryDao.upsertProgress(
                LibraryProgressEntity(
                    bookId = bookId,
                    lastChapterIndex = chapterIndex,
                    lastPageIndex = pageIndex,
                    scrollOffset = scrollOffset,
                    readingTimeSeconds = (prev?.readingTimeSeconds ?: 0L) + addSeconds.coerceAtLeast(0L),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun saveImportedBook(book: LibraryBookEntity, chapters: List<LibraryChapterEntity>) =
        withContext(Dispatchers.IO) {
            libraryDao.upsertBook(book)
            if (chapters.isNotEmpty()) {
                libraryDao.upsertChapters(chapters)
            }
        }

    suspend fun deleteBookAndFile(book: LibraryBookEntity) = withContext(Dispatchers.IO) {
        book.localPath?.let { path ->
            runCatching { File(path).delete() }
        }
        libraryDao.deleteChapters(book.id)
        libraryDao.deleteBookmarksForBook(book.id)
        libraryDao.deleteProgress(book.id)
        libraryDao.deleteBook(book.id)
    }
}
