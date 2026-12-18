package com.example.data

import kotlinx.coroutines.flow.Flow

class BrowserRepository(
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao,
) {
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeAll()
    val speedDial: Flow<List<BookmarkEntity>> = bookmarkDao.observeSpeedDial()
    val recentHistory: Flow<List<HistoryEntity>> = historyDao.observeRecent()

    suspend fun seedDefaultSpeedDialIfEmpty() {
        if (bookmarkDao.count() == 0) {
            bookmarkDao.insertAll(defaultSpeedDialItems())
        }
    }

    suspend fun toggleBookmark(title: String, url: String): Boolean {
        val existing = bookmarkDao.findByUrl(url)
        return if (existing != null) {
            if (!existing.isSpeedDial) {
                bookmarkDao.deleteById(existing.id)
                false
            } else {
                true
            }
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    title = title.ifBlank { url },
                    url = url,
                    isSpeedDial = false,
                    accentColorHex = pickAccentForUrl(url),
                ),
            )
            true
        }
    }

    suspend fun addSpeedDial(title: String, url: String) {
        val existing = bookmarkDao.findByUrl(url)
        if (existing != null) {
            bookmarkDao.insert(existing.copy(title = title.ifBlank { existing.title }, isSpeedDial = true))
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    title = title.ifBlank { url },
                    url = url,
                    isSpeedDial = true,
                    accentColorHex = pickAccentForUrl(url),
                    sortOrder = 99,
                ),
            )
        }
    }

    suspend fun deleteBookmark(id: Long) = bookmarkDao.deleteById(id)

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url == "about:blank") return
        historyDao.insert(
            HistoryEntity(
                title = title.ifBlank { url },
                url = url,
                visitedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteHistoryItem(id: Long) = historyDao.deleteById(id)

    suspend fun clearHistory() = historyDao.clearAll()

    companion object {
        fun pickAccentForUrl(url: String): Long {
            val palette = listOf(
                0xFF006D77L,
                0xFF0F766EL,
                0xFF2563EBL,
                0xFF7C3AEDL,
                0xFFDB2777L,
                0xFFDC2626L,
                0xFFD97706L,
                0xFF059669L,
                0xFF334155L,
            )
            val hash = url.lowercase().hashCode()
            val index = ((hash % palette.size) + palette.size) % palette.size
            return palette[index]
        }

        private fun defaultSpeedDialItems(): List<BookmarkEntity> = listOf(
            BookmarkEntity(title = "Google", url = "https://www.google.com", isSpeedDial = true, accentColorHex = 0xFF2563EBL, sortOrder = 1),
            BookmarkEntity(title = "YouTube", url = "https://m.youtube.com", isSpeedDial = true, accentColorHex = 0xFFDC2626L, sortOrder = 2),
            BookmarkEntity(title = "Facebook", url = "https://m.facebook.com", isSpeedDial = true, accentColorHex = 0xFF1D4ED8L, sortOrder = 3),
            BookmarkEntity(title = "Wikipedia", url = "https://bn.m.wikipedia.org", isSpeedDial = true, accentColorHex = 0xFF334155L, sortOrder = 4),
            BookmarkEntity(title = "GitHub", url = "https://github.com", isSpeedDial = true, accentColorHex = 0xFF1E293BL, sortOrder = 5),
            BookmarkEntity(title = "Reddit", url = "https://www.reddit.com", isSpeedDial = true, accentColorHex = 0xFFEA580CL, sortOrder = 6),
            BookmarkEntity(title = "BBC বাংলা", url = "https://www.bbc.com/bengali", isSpeedDial = true, accentColorHex = 0xFFB91C1CL, sortOrder = 7),
            BookmarkEntity(title = "প্রথম আলো", url = "https://www.prothomalo.com", isSpeedDial = true, accentColorHex = 0xFF0F766EL, sortOrder = 8),
        )
    }
}
