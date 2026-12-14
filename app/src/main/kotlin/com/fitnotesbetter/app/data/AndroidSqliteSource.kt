package com.fitnotesbetter.app.data

import android.database.sqlite.SQLiteDatabase
import com.fitnotesbetter.core.backup.TableSource

/** Read-only [TableSource] backed by Android's own SQLite, so no JDBC driver is needed on device. */
class AndroidSqliteSource(path: String) : TableSource, AutoCloseable {

    private val db: SQLiteDatabase = SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY)

    override fun columns(table: String): Set<String> {
        if (!tableExists(table)) return emptySet()
        val result = linkedSetOf<String>()
        db.rawQuery("PRAGMA table_info(${quote(table)})", null).use { c ->
            val nameIdx = c.getColumnIndexOrThrow("name")
            while (c.moveToNext()) result += c.getString(nameIdx)
        }
        return result
    }

    override fun rows(table: String): List<Map<String, Any?>> {
        if (!tableExists(table)) return emptyList()
        val out = mutableListOf<Map<String, Any?>>()
        db.rawQuery("SELECT * FROM ${quote(table)} ORDER BY rowid", null).use { c ->
            val names = c.columnNames
            while (c.moveToNext()) {
                val row = LinkedHashMap<String, Any?>(names.size)
                names.forEachIndexed { i, name ->
                    row[name] = when (c.getType(i)) {
                        android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                        android.database.Cursor.FIELD_TYPE_FLOAT -> c.getDouble(i)
                        android.database.Cursor.FIELD_TYPE_STRING -> c.getString(i)
                        else -> null
                    }
                }
                out += row
            }
        }
        return out
    }

    private fun tableExists(table: String): Boolean =
        db.rawQuery("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?", arrayOf(table)).use { it.moveToFirst() }

    override fun close() = db.close()

    private fun quote(identifier: String): String = "\"" + identifier.replace("\"", "\"\"") + "\""
}
