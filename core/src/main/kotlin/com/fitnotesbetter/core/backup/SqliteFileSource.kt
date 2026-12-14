package com.fitnotesbetter.core.backup

import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.sql.Connection
import java.sql.DriverManager
import java.util.zip.GZIPInputStream
import org.sqlite.SQLiteConfig

/**
 * Opens a `.fitnotes` backup. The file is a plain SQLite database in the copy we tested.
 * A gzip-wrapped database is also accepted, since the APK code can gunzip it.
 * Decompressed data goes to a temp file that is deleted on [close].
 */
class SqliteFileSource private constructor(
    private val connection: Connection,
    private val tempFile: File?,
) : TableSource, AutoCloseable {

    override fun columns(table: String): Set<String> {
        if (!tableExists(table)) return emptySet()
        val result = linkedSetOf<String>()
        connection.createStatement().use { st ->
            st.executeQuery("PRAGMA table_info(${quote(table)})").use { rs ->
                while (rs.next()) result += rs.getString("name")
            }
        }
        return result
    }

    override fun rows(table: String): List<Map<String, Any?>> {
        if (!tableExists(table)) return emptyList()
        val out = mutableListOf<Map<String, Any?>>()
        connection.createStatement().use { st ->
            st.executeQuery("SELECT * FROM ${quote(table)} ORDER BY rowid").use { rs ->
                val meta = rs.metaData
                val names = (1..meta.columnCount).map { meta.getColumnLabel(it) }
                while (rs.next()) {
                    val row = LinkedHashMap<String, Any?>(names.size)
                    names.forEachIndexed { i, name -> row[name] = rs.getObject(i + 1) }
                    out += row
                }
            }
        }
        return out
    }

    private fun tableExists(table: String): Boolean =
        connection.prepareStatement(
            "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
        ).use { ps ->
            ps.setString(1, table)
            ps.executeQuery().use { it.next() }
        }

    override fun close() {
        connection.close()
        tempFile?.delete()
    }

    companion object {
        private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
        private val GZIP_MAGIC = byteArrayOf(0x1f, 0x8b.toByte())

        /** Opens [file], which must be a SQLite database, optionally gzip-compressed. */
        fun open(file: File): SqliteFileSource {
            val header = file.inputStream().use { it.readNBytes(16) }
            val (dbFile, temp) = when {
                header.startsWith(GZIP_MAGIC) -> {
                    val tmp = Files.createTempFile("fitnotes", ".sqlite").toFile()
                    GZIPInputStream(file.inputStream()).use { copy(it, tmp) }
                    tmp to tmp
                }
                header.startsWith(SQLITE_HEADER) -> file to null
                else -> throw IllegalArgumentException(
                    "Not a FitNotes backup: expected SQLite or gzip-compressed SQLite data",
                )
            }
            val props = SQLiteConfig().apply { setReadOnly(true) }.toProperties()
            val conn = DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}", props)
            return SqliteFileSource(conn, temp)
        }

        private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
            size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

        private fun copy(input: InputStream, target: File) {
            target.outputStream().use { input.copyTo(it) }
        }

        private fun quote(identifier: String): String = "\"" + identifier.replace("\"", "\"\"") + "\""
    }
}
