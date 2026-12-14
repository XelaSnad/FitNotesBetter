package com.fitnotesbetter.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fitnotesbetter.core.db.RoomMigrations

@Database(
    entities = [CategoryEntity::class, ExerciseEntity::class, SetEntity::class, BodyWeightEntity::class,
        RoutineEntity::class, RoutineSectionEntity::class, RoutineExerciseEntity::class,
        MeasurementTypeEntity::class, MeasurementRecordEntity::class, BarbellEntity::class, PlateEntity::class, GoalEntity::class],
    version = 8,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        private fun migration(from: Int, to: Int, sql: List<String>) = object : Migration(from, to) {
            override fun migrate(db: SupportSQLiteDatabase) = sql.forEach { db.execSQL(it) }
        }

        /** Real migrations for versions 5 to 8. Versions 1 to 4 were never released, so they still rebuild. */
        val MIGRATIONS: Array<Migration> = arrayOf(
            migration(5, 6, RoomMigrations.v5To6),
            migration(6, 7, RoomMigrations.v6To7),
            migration(7, 8, RoomMigrations.v7To8),
        )

        /** One shared database for the app and its background backup. */
        fun open(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "fitnotes_better.db")
                .addMigrations(*MIGRATIONS)
                // Unreleased schemas before version 5 are rebuilt from a backup.
                .fallbackToDestructiveMigrationFrom(1, 2, 3, 4)
                .build()
                .also { instance = it }
        }
    }
}
