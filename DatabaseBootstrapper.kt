package com.shafii.encyclopedia.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream

object DatabaseBootstrapper {
    private const val ASSET_GZ_PATH = "db/shafii_encyclopedia_master.db.gz"
    private const val DB_FILE_NAME = "shafii_encyclopedia_master.db"
    private const val PREFS_NAME = "shafii_db_bootstrap"
    private const val KEY_INSTALLED_VERSION = "installed_content_version"
    private const val EXPECTED_CONTENT_VERSION = "7.0.0-backbone-complete-4500"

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

            val expectedUncompressedBytes = 34_529_280L
            var copiedBytes = 0L

            context.assets.open(ASSET_GZ_PATH).use { assetStream ->
                GZIPInputStream(BufferedInputStream(assetStream, 65536)).use { gzipStream ->
                    FileOutputStream(tempFile).use { out ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            val read = gzipStream.read(buffer)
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
}
