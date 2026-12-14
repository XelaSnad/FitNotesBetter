package com.fitnotesbetter.app.data

import android.content.Context
import android.net.Uri
import com.fitnotesbetter.core.backup.FitNotesBackupReader
import com.fitnotesbetter.core.model.Backup
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * Copies a picked `.fitnotes` file out of the content provider into the app cache, unwraps gzip
 * if present, and reads it with [FitNotesBackupReader]. Nothing is written to shared storage.
 */
object BackupImporter {

    private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    fun import(context: Context, uri: Uri): Backup {
        val work = File(context.cacheDir, "import-${System.nanoTime()}.sqlite")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bufferedHead = java.io.BufferedInputStream(input).also { it.mark(2) }
                val magic = bufferedHead.readNBytes(2)
                bufferedHead.reset()
                if (magic.size == 2 && magic[0] == 0x1f.toByte() && magic[1] == 0x8b.toByte()) {
                    GZIPInputStream(bufferedHead).use { gz -> work.outputStream().use { gz.copyTo(it) } }
                } else {
                    work.outputStream().use { bufferedHead.copyTo(it) }
                }
            } ?: throw IllegalArgumentException("Could not open the selected file")

            val header = work.inputStream().use { it.readNBytes(SQLITE_HEADER.size) }
            require(header.contentEquals(SQLITE_HEADER)) { "Not a FitNotes backup" }

            return AndroidSqliteSource(work.absolutePath).use { FitNotesBackupReader.read(it) }
        } finally {
            work.delete()
        }
    }
}
