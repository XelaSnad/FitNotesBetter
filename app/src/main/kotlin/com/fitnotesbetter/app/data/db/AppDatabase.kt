package com.fitnotesbetter.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CategoryEntity::class, ExerciseEntity::class, SetEntity::class, BodyWeightEntity::class,
        RoutineEntity::class, RoutineSectionEntity::class, RoutineExerciseEntity::class,
        MeasurementTypeEntity::class, MeasurementRecordEntity::class, BarbellEntity::class, PlateEntity::class, GoalEntity::class],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        fun open(context: Context): AppDatabase =
            // Version 1 was never released, so schema changes before release use a destructive migration.
            // Replace this with real Migration objects before the first public release.
            Room.databaseBuilder(context, AppDatabase::class.java, "fitnotes_better.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
