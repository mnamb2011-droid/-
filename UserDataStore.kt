package com.shafii.encyclopedia.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.shafii.encyclopedia.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserDataStore(context: Context) {

    private val helper = UserDbHelper(context.applicationContext)
    private val prefs = context.applicationContext.getSharedPreferences("shafii_reader_prefs", Context.MODE_PRIVATE)

    fun getReaderSettings(): ReaderSettings {
        val themeName = prefs.getString("theme", ReadingTheme.PARCHMENT.name) ?: ReadingTheme.PARCHMENT.name
        val theme = runCatching { ReadingTheme.valueOf(themeName) }.getOrDefault(ReadingTheme.PARCHMENT)
        val fontSize = prefs.getFloat("font_size", 17f).coerceIn(13f, 28f)
        val lineHeight = prefs.getFloat("line_height", 1.65f).coerceIn(1.35f, 2.1f)
        return ReaderSettings(theme, fontSize, lineHeight)
    }

    fun saveReaderSettings(settings: ReaderSettings) {
        prefs.edit()
            .putString("theme", settings.theme.name)
            .putFloat("font_size", settings.fontSizeSp)
            .putFloat("line_height", settings.lineHeightMultiplier)
            .apply()
    }

    suspend fun getBookmarks(): List<BookmarkEntry> = withContext(Dispatchers.IO) {
        val list = mutableListOf<BookmarkEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT issue_id, title_ar, book_title_ar, brief_ruling_ar, created_at FROM bookmarks ORDER BY created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    BookmarkEntry(
                        issueId = c.getInt(0),
                        titleAr = c.getString(1),
                        bookTitleAr = c.getString(2),
                        briefRulingAr = c.getString(3),
                        createdAt = c.getLong(4)
                    )
                )
            }
        }
        list
    }

    suspend fun isBookmarked(issueId: Int): Boolean = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery(
            "SELECT 1 FROM bookmarks WHERE issue_id = ? LIMIT 1",
            arrayOf(issueId.toString())
        ).use { it.moveToFirst() }
    }

    suspend fun toggleBookmark(issue: IssueDetail): Boolean = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM bookmarks WHERE issue_id = ? LIMIT 1",
            arrayOf(issue.id.toString())
        ).use { it.moveToFirst() }
        if (exists) {
            db.delete("bookmarks", "issue_id = ?", arrayOf(issue.id.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("issue_id", issue.id)
                put("title_ar", issue.titleAr)
                put("book_title_ar", issue.bookTitleAr)
                put("brief_ruling_ar", issue.briefRulingAr)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("bookmarks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    suspend fun getNoteForIssue(issueId: Int): String? = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery(
            "SELECT note_text FROM notes WHERE issue_id = ? LIMIT 1",
            arrayOf(issueId.toString())
        ).use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }

    suspend fun saveNote(issueId: Int, issueTitleAr: String, noteText: String) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        if (noteText.isBlank()) {
            db.delete("notes", "issue_id = ?", arrayOf(issueId.toString()))
        } else {
            val cv = ContentValues().apply {
                put("issue_id", issueId)
                put("issue_title_ar", issueTitleAr)
                put("note_text", noteText.trim())
                put("updated_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("notes", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    suspend fun getAllNotes(): List<UserNoteEntry> = withContext(Dispatchers.IO) {
        val list = mutableListOf<UserNoteEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT issue_id, issue_title_ar, note_text, updated_at FROM notes ORDER BY updated_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    UserNoteEntry(
                        issueId = c.getInt(0),
                        issueTitleAr = c.getString(1),
                        noteText = c.getString(2),
                        updatedAt = c.getLong(3)
                    )
                )
            }
        }
        list
    }

    suspend fun recordHistory(issueId: Int, titleAr: String, bookTitleAr: String) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val cv = ContentValues().apply {
            put("issue_id", issueId)
            put("title_ar", titleAr)
            put("book_title_ar", bookTitleAr)
            put("visited_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        db.execSQL(
            "DELETE FROM history WHERE issue_id NOT IN (SELECT issue_id FROM history ORDER BY visited_at DESC LIMIT 40)"
        )
    }

    suspend fun getHistory(): List<HistoryEntry> = withContext(Dispatchers.IO) {
        val list = mutableListOf<HistoryEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT issue_id, title_ar, book_title_ar, visited_at FROM history ORDER BY visited_at DESC LIMIT 30",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    HistoryEntry(
                        issueId = c.getInt(0),
                        titleAr = c.getString(1),
                        bookTitleAr = c.getString(2),
                        visitedAt = c.getLong(3)
                    )
                )
            }
        }
        list
    }

    suspend fun addRecentSearch(query: String) = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext
        val db = helper.writableDatabase
        val cv = ContentValues().apply {
            put("query_text", trimmed)
            put("searched_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("recent_searches", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        db.execSQL(
            "DELETE FROM recent_searches WHERE query_text NOT IN (SELECT query_text FROM recent_searches ORDER BY searched_at DESC LIMIT 12)"
        )
    }

    suspend fun getRecentSearches(): List<String> = withContext(Dispatchers.IO) {
        val list = mutableListOf<String>()
        helper.readableDatabase.rawQuery(
            "SELECT query_text FROM recent_searches ORDER BY searched_at DESC LIMIT 12",
            null
        ).use { c ->
            while (c.moveToNext()) list.add(c.getString(0))
        }
        list
    }

    suspend fun clearRecentSearches() = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("recent_searches", null, null)
    }

    private class UserDbHelper(context: Context) : SQLiteOpenHelper(context, "shafii_user_data.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE bookmarks (
                    issue_id INTEGER PRIMARY KEY NOT NULL,
                    title_ar TEXT NOT NULL,
                    book_title_ar TEXT NOT NULL,
                    brief_ruling_ar TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE notes (
                    issue_id INTEGER PRIMARY KEY NOT NULL,
                    issue_title_ar TEXT NOT NULL,
                    note_text TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE history (
                    issue_id INTEGER PRIMARY KEY NOT NULL,
                    title_ar TEXT NOT NULL,
                    book_title_ar TEXT NOT NULL,
                    visited_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE recent_searches (
                    query_text TEXT PRIMARY KEY NOT NULL,
                    searched_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
}
