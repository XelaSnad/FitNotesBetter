package com.fitnotesbetter.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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

        /** One shared database for the app and its background backup. */
        fun open(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "fitnotes_better.db")
                // Schema changes before release use a destructive migration, so local data is rebuilt from a
                // backup. Replace this with real Migration objects before the first public release.
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}
