package com.fitnotesbetter.core.catalog

import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.store.WorkoutStore

/**
 * The categories and exercises FitNotes ships with. The exercise names, categories and types were read from the
 * FitNotes APK's first-run data (96 exercises). The category names and colours are the ones in the sample backup,
 * whose default categories were unchanged. [seed] adds them to an empty store, so a fresh install has the same
 * starting list without an import.
 */
object DefaultCatalog {

    data class DefaultCategory(val id: Long, val name: String, val colourArgb: Int)

    data class DefaultExercise(val name: String, val categoryId: Long, val type: ExerciseType)

    val categories: List<DefaultCategory> = listOf(
        DefaultCategory(1, "Shoulders", -7453523),
        DefaultCategory(2, "Triceps", -14176672),
        DefaultCategory(3, "Biceps", -812014),
        DefaultCategory(4, "Chest", -4179669),
        DefaultCategory(5, "Back", -14057287),
        DefaultCategory(6, "Legs", -11226442),
        DefaultCategory(7, "Abs", -13877680),
        DefaultCategory(8, "Cardio", -8418163),
    )

    val exercises: List<DefaultExercise> = listOf(
        DefaultExercise("Overhead Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Dumbbell Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Lateral Dumbbell Raise", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Front Dumbbell Raise", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Push Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Behind The Neck Barbell Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Hammer Strength Shoulder Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Dumbbell Lateral Raise", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Lateral Machine Raise", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Rear Delt Dumbbell Raise", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Rear Delt Machine Fly", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Arnold Dumbbell Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("One-Arm Standing Dumbbell Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Cable Face Pull", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Log Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Smith Machine Overhead Press", 1, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Close Grip Barbell Bench Press", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("V-Bar Push Down", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Parallel Bar Triceps Dip", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Lying Triceps Extension", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Rope Push Down", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Cable Overhead Triceps Extension", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("EZ-Bar Skullcrusher", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Overhead Triceps Extension", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Ring Dip", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Smith Machine Close Grip Bench Press", 2, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("EZ-Bar Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Incline Dumbbell Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Machine Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Hammer Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Cable Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("EZ-Bar Preacher Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Concentration Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Preacher Curl", 3, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Flat Barbell Bench Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Flat Dumbbell Bench Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Incline Barbell Bench Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Decline Barbell Bench Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Incline Dumbbell Bench Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Flat Dumbbell Fly", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Incline Dumbbell Fly", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Cable Crossover", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Incline Hammer Strength Chest Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Decline Hammer Strength Chest Press", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Machine Fly", 4, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Deadlift", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Pull Up", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Chin Up", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Neutral Chin Up", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dumbbell Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Pendlay Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Lat Pulldown", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Hammer Strength Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Cable Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("T-Bar Row", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Shrug", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Machine Shrug", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Straight-Arm Cable Pushdown", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Rack Pull", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Good Morning", 5, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Squat", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Front Squat", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Leg Press", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Leg Extension Machine", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Leg Curl Machine", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Standing Calf Raise Machine", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Donkey Calf Raise", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Calf Raise", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Barbell Glute Bridge", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Glute-Ham Raise", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Lying Leg Curl Machine", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Romanian Deadlift", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Stiff-Legged Deadlift", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Sumo Deadlift", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Seated Calf Raise Machine", 6, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Ab-Wheel Rollout", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Cable Crunch", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Crunch", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Crunch Machine", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Decline Crunch", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Dragon Flag", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Hanging Knee Raise", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Hanging Leg Raise", 7, ExerciseType.WEIGHT_AND_REPS),
        DefaultExercise("Plank", 7, ExerciseType.WEIGHT_AND_TIME),
        DefaultExercise("Side Plank", 7, ExerciseType.WEIGHT_AND_TIME),
        DefaultExercise("Cycling", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Walking", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Rowing Machine", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Stationary Bike", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Swimming", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Running (Treadmill)", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Running (Outdoor)", 8, ExerciseType.DISTANCE_AND_TIME),
        DefaultExercise("Elliptical Trainer", 8, ExerciseType.DISTANCE_AND_TIME),
    )

    /** Adds the default categories and exercises. Returns how many exercises were added. */
    fun seed(store: WorkoutStore): Int {
        val createdIds = categories.associate { it.id to store.addCategory(it.name, it.colourArgb).id }
        exercises.forEach { store.addExercise(it.name, createdIds.getValue(it.categoryId), type = it.type) }
        return exercises.size
    }

    /** True when [store] has no categories and no exercises yet, so the defaults can go in. */
    fun isEmpty(store: WorkoutStore): Boolean {
        val log = store.snapshot()
        return log.categories.isEmpty() && log.exercises.isEmpty()
    }
}
