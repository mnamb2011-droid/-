package com.shafii.encyclopedia.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

object DatabaseBootstrapper {
    private val CANDIDATE_ASSET_PATHS = listOf(
        "db/shafii_encyclopedia_master.bin",
        "db/shafii_encyclopedia_master.db.gz",
        "db/shafii_encyclopedia_master.db",
        "shafii_encyclopedia_master.bin",
        "shafii_encyclopedia_master.db.gz",
        "shafii_encyclopedia_master.db"
    )
    private const val DB_FILE_NAME = "shafii_encyclopedia_master.db"
    private const val PREFS_NAME = "shafii_db_bootstrap"
    private const val KEY_INSTALLED_VERSION = "installed_content_version"
    private const val EXPECTED_CONTENT_VERSION = "7.3.0-tier2-6800-with-golden-rules"

    @Volatile
    private var cachedDb: SQLiteDatabase? = null

    suspend fun ensureDatabaseReady(
        context: Context,
        onProgress: (Float) -> Unit = {}
    ): SQLiteDatabase = withContext(Dispatchers.IO) {
        cachedDb?.let { existing ->
            if (existing.isOpen) return@withContext existing
        }

        val dbFile = context.getDatabasePath(DB_FILE_NAME)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val installedVersion = prefs.getString(KEY_INSTALLED_VERSION, null)

        val needsInstall = !dbFile.exists() ||
            dbFile.length() < 1_000_000L ||
            installedVersion != EXPECTED_CONTENT_VERSION

        if (needsInstall) {
            onProgress(0.05f)
            dbFile.parentFile?.mkdirs()
            val tempFile = File(dbFile.parentFile, "$DB_FILE_NAME.tmp")
            if (tempFile.exists()) tempFile.delete()

            val expectedUncompressedBytes = 54_169_600L
            var copiedBytes = 0L

            val assetPath = resolveDatabaseAssetPath(context)
            context.assets.open(assetPath).use { rawStream ->
                val buffered = BufferedInputStream(rawStream, 65536)
                buffered.mark(4)
                val b0 = buffered.read()
                val b1 = buffered.read()
                buffered.reset()

                val isGzip = (b0 == 0x1F && b1 == 0x8B)
                val sourceStream: InputStream = if (isGzip) {
                    GZIPInputStream(buffered, 65536)
                } else {
                    buffered
                }

                sourceStream.use { input ->
                    FileOutputStream(tempFile).use { out ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            out.write(buffer, 0, read)
                            copiedBytes += read
                            val p = (copiedBytes.toFloat() / expectedUncompressedBytes.toFloat())
                                .coerceIn(0.05f, 0.96f)
                            onProgress(p)
                        }
                        out.flush()
                    }
                }
            }

            if (dbFile.exists()) dbFile.delete()
            if (!tempFile.renameTo(dbFile)) {
                tempFile.copyTo(dbFile, overwrite = true)
                tempFile.delete()
            }
            prefs.edit().putString(KEY_INSTALLED_VERSION, EXPECTED_CONTENT_VERSION).apply()
            onProgress(1f)
        } else {
            onProgress(1f)
        }

        val db = SQLiteDatabase.openDatabase(
            dbFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS
        )
        cachedDb = db
        db
    }

    private fun resolveDatabaseAssetPath(context: Context): String {
        val assetManager = context.assets
        for (path in CANDIDATE_ASSET_PATHS) {
            try {
                assetManager.open(path).close()
                return path
            } catch (_: Exception) {
                // Try next candidate
            }
        }
        val dbDirFiles = runCatching { assetManager.list("db")?.toList().orEmpty() }.getOrDefault(emptyList())
        dbDirFiles.firstOrNull { it.contains("shafii", ignoreCase = true) }?.let {
            return "db/$it"
        }
        val rootFiles = runCatching { assetManager.list("")?.toList().orEmpty() }.getOrDefault(emptyList())
        rootFiles.firstOrNull { it.contains("shafii", ignoreCase = true) }?.let {
            return it
        }
        throw IllegalStateException(
            "تعذر العثور على ملف قاعدة البيانات داخل التطبيق (db=$dbDirFiles)"
        )
    }
}
