package com.fitnotesbetter.app.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.fitnotesbetter.app.data.BackupExporter
import com.fitnotesbetter.app.data.RoomWorkoutStore
import com.fitnotesbetter.app.data.db.AppDatabase
import com.fitnotesbetter.app.settings.SettingsStore
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Writes a .fitnotes backup into the folder the user chose, once a day. The file is overwritten each time, so the
 * folder holds the latest copy. Runs without a Google sign-in.
 */
class AutoBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val folder = SettingsStore(applicationContext).autoBackupFolder() ?: return Result.success()
        return try {
            val dir = DocumentFile.fromTreeUri(applicationContext, Uri.parse(folder)) ?: return Result.failure()
            val file = dir.findFile(FILE_NAME) ?: dir.createFile("application/octet-stream", FILE_NAME)
                ?: return Result.retry()
            val store = RoomWorkoutStore(AppDatabase.open(applicationContext).workoutDao())
            withContext(Dispatchers.IO) {
                val unit = SettingsStore(applicationContext).load().weightUnit
                BackupExporter.export(applicationContext, store.snapshot(), unit, file.uri)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val FILE_NAME = "FitNotes_Better_auto.fitnotes"
        private const val WORK_NAME = "auto-backup"

        /** Starts the daily backup, and runs one now so the user sees the file straight away. */
        fun enable(context: Context) {
            val manager = WorkManager.getInstance(context)
            manager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<AutoBackupWorker>(1, TimeUnit.DAYS).build(),
            )
            manager.enqueue(OneTimeWorkRequestBuilder<AutoBackupWorker>().build())
        }

        fun disable(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
