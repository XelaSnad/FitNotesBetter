package com.fitnotesbetter.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.fitnotesbetter.core.export.FitNotesExporter
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.io.File

/** Writes a FitNotes-format database with Android SQLite, then copies it to the file the user chose. */
object BackupExporter {

    private class AndroidTarget(private val db: SQLiteDatabase) : FitNotesExporter.SqlTarget {
        override fun execute(sql: String, args: List<Any?>) {
            if (args.isEmpty()) db.execSQL(sql) else db.execSQL(sql, args.toTypedArray())
        }

        override fun setUserVersion(version: Int) {
            db.version = version
        }
    }

    /** Returns how many sets had fractional weights rounded to whole numbers. */
    fun export(context: Context, log: WorkoutLog, unit: WeightUnit, target: Uri): Int {
        val work = File(context.cacheDir, "export-${System.nanoTime()}.fitnotes")
        try {
            val db = SQLiteDatabase.openOrCreateDatabase(work, null)
            val rounded = try {
                FitNotesExporter.export(log, unit, AndroidTarget(db)).roundedSets
            } finally {
                db.close()
            }
            context.contentResolver.openOutputStream(target, "wt")?.use { out ->
                work.inputStream().use { it.copyTo(out) }
            } ?: throw IllegalStateException("Could not open the chosen file for writing")
            return rounded
        } finally {
            work.delete()
        }
    }
}
