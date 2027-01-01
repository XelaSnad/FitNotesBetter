package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.format.SetFormat
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate

/** Pounds to kilograms. Volume is always compared in kg. */
const val KG_PER_LB = 0.45359237

/**
 * One set in a timed session. Reps and weight are as entered, in [unit].
 *
 * [logId] is set for a set that was already in the workout log, not ticked, when the workout started.
 * [label] describes a set that is not reps × weight (a distance or a time), which cannot be edited here.
 */
data class TimedSet(
    val reps: Int,
    val weight: Double,
    val unit: WeightUnit,
    /** Only done sets count towards the summary and personal bests. */
    val done: Boolean = true,
    val logId: Long? = null,
    val label: String? = null,
) {
    val weightKg: Double get() = if (unit == WeightUnit.KG) weight else weight * KG_PER_LB

    /** Volume for this set in kg: reps × weight. */
    val volumeKg: Double get() = reps * weightKg
}

/** An exercise in the session with the sets logged so far. */
data class TimedExercise(
    val name: String,
    val sets: List<TimedSet> = emptyList(),
)

/**
 * A workout the user is doing right now, with a running timer.
 *
 * Immutable: every change returns a new value, so the UI can keep the timer state in one place
 * and tests can drive it with a fake clock. Times are epoch milliseconds from the caller's clock.
 *
 * [plannedTitle] is set when the session started from a workout the user planned earlier. Its
 * exercises are seeded with no sets, and the user fills them in as they go.
 */
data class ActiveWorkout(
    val startedAtMillis: Long,
    val plannedTitle: String? = null,
    val exercises: List<TimedExercise> = emptyList(),
    val finishedAtMillis: Long? = null,
) {
    val isFinished: Boolean get() = finishedAtMillis != null

    /** Elapsed time. Stops growing once the workout is finished. Never negative. */
    fun elapsedMillis(nowMillis: Long): Long =
        ((finishedAtMillis ?: nowMillis) - startedAtMillis).coerceAtLeast(0L)

    /** Total reps × weight across all done sets, in kg. */
    val totalVolumeKg: Double get() = exercises.sumOf { ex -> ex.sets.filter { it.done }.sumOf { it.volumeKg } }

    /**
     * Brings in the sets logged for [date] that are not ticked yet, still not done, so they can be ticked off
     * during the workout. Sets already in the workout are not added twice.
     */
    fun carryOver(log: WorkoutLog, date: LocalDate): ActiveWorkout {
        val byId = log.exercises.associateBy { it.id }
        val present = exercises.flatMap { ex -> ex.sets.mapNotNull { it.logId } }.toSet()
        var result = exercises
        log.sets.filter { it.date == date && !it.isComplete && it.id !in present }.sortedBy { it.id }.forEach { logged ->
            val exercise = byId[logged.exerciseId] ?: return@forEach
            val name = exercise.name.trim()
            val set = logged.toTimedSet(exercise.type)
            val index = result.indexOfFirst { it.name.equals(name, ignoreCase = true) }
            result = if (index >= 0) {
                result.mapIndexed { i, ex -> if (i == index) ex.copy(sets = ex.sets + set) else ex }
            } else {
                result + TimedExercise(name, listOf(set))
            }
        }
        return copy(exercises = result)
    }

    /**
     * Makes the carried-over sets match the log, which owns them: a tick, edit or delete made there shows here.
     * A finished workout is left as it is.
     */
    fun syncWith(log: WorkoutLog): ActiveWorkout {
        if (isFinished) return this
        val logged = log.sets.associateBy { it.id }
        val types = log.exercises.associate { it.id to it.type }
        val updated = exercises.mapNotNull { ex ->
            val sets = ex.sets.mapNotNull { set ->
                if (set.logId == null) {
                    set
                } else {
                    logged[set.logId]?.let { it.toTimedSet(types[it.exerciseId] ?: ExerciseType.WEIGHT_AND_REPS) }
                }
            }
            if (sets.isEmpty() && ex.sets.isNotEmpty() && plannedTitle == null) null else ex.copy(sets = sets)
        }
        return copy(exercises = updated)
    }

    /** Ticks or unticks one set. Out-of-range positions leave the workout unchanged. */
    fun setDone(exerciseIndex: Int, setIndex: Int, done: Boolean): ActiveWorkout {
        check(!isFinished) { "The workout is already finished." }
        val ex = exercises.getOrNull(exerciseIndex) ?: return this
        val old = ex.sets.getOrNull(setIndex) ?: return this
        val sets = ex.sets.toMutableList().also { it[setIndex] = old.copy(done = done) }
        return copy(exercises = exercises.toMutableList().also { it[exerciseIndex] = ex.copy(sets = sets) })
    }

    /** Removes several sets at once, each given as (exercise index, set index). */
    fun removeSets(positions: Set<Pair<Int, Int>>): ActiveWorkout =
        positions.sortedWith(compareByDescending<Pair<Int, Int>> { it.first }.thenByDescending { it.second })
            .fold(this) { workout, (exercise, set) -> workout.removeSet(exercise, set) }

    /**
     * Adds a set to the exercise with this name, or adds the exercise if it is new.
     * Names are compared ignoring case and surrounding spaces. Throws if the workout is finished
     * or the input is not valid, so the UI can show the message.
     */
    fun addSet(exerciseName: String, reps: Int, weight: Double, unit: WeightUnit): ActiveWorkout {
        check(!isFinished) { "The workout is already finished." }
        val name = exerciseName.trim()
        require(name.isNotEmpty()) { "Exercise name is required." }
        require(reps > 0) { "Reps must be more than zero." }
        require(weight >= 0 && weight.isFinite()) { "Weight must be zero or more." }
        val set = TimedSet(reps, weight, unit)
        val index = exercises.indexOfFirst { it.name.equals(name, ignoreCase = true) }
        val updated = if (index >= 0) {
            exercises.toMutableList().also { it[index] = it[index].copy(sets = it[index].sets + set) }
        } else {
            exercises + TimedExercise(name, listOf(set))
        }
        return copy(exercises = updated)
    }

    /**
     * Removes one set. An exercise that was added by logging a set disappears with its last set; an exercise
     * seeded from a plan stays, with no sets. Out-of-range positions leave the workout unchanged.
     */
    fun removeSet(exerciseIndex: Int, setIndex: Int): ActiveWorkout {
        check(!isFinished) { "The workout is already finished." }
        val ex = exercises.getOrNull(exerciseIndex) ?: return this
        if (setIndex !in ex.sets.indices) return this
        val sets = ex.sets.filterIndexed { i, _ -> i != setIndex }
        val updated = exercises.toMutableList()
        if (sets.isEmpty() && plannedTitle == null) updated.removeAt(exerciseIndex) else updated[exerciseIndex] = ex.copy(sets = sets)
        return copy(exercises = updated)
    }

    /**
     * Changes the reps and weight of one logged set, keeping its unit. Throws if the workout is finished or the
     * input is not valid. Out-of-range positions leave the workout unchanged.
     */
    fun updateSet(exerciseIndex: Int, setIndex: Int, reps: Int, weight: Double): ActiveWorkout {
        check(!isFinished) { "The workout is already finished." }
        require(reps > 0) { "Reps must be more than zero." }
        require(weight >= 0 && weight.isFinite()) { "Weight must be zero or more." }
        val ex = exercises.getOrNull(exerciseIndex) ?: return this
        val old = ex.sets.getOrNull(setIndex) ?: return this
        val sets = ex.sets.toMutableList().also { it[setIndex] = old.copy(reps = reps, weight = weight) }
        return copy(exercises = exercises.toMutableList().also { it[exerciseIndex] = ex.copy(sets = sets) })
    }

    /** Stops the timer. Calling it again keeps the first finish time. */
    fun finish(nowMillis: Long): ActiveWorkout =
        if (isFinished) this else copy(finishedAtMillis = nowMillis.coerceAtLeast(startedAtMillis))

    companion object {
        /** Starts a free session with no planned exercises. */
        fun startFree(nowMillis: Long): ActiveWorkout = ActiveWorkout(startedAtMillis = nowMillis)

        /** Starts a session from a planned workout. Each planned exercise begins with no sets. */
        fun startFromPlan(title: String, exerciseNames: List<String>, nowMillis: Long): ActiveWorkout {
            require(title.isNotBlank()) { "Workout title is required." }
            val seeded = exerciseNames
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .map { TimedExercise(it) }
            return ActiveWorkout(startedAtMillis = nowMillis, plannedTitle = title.trim(), exercises = seeded)
        }
    }
}

private fun LoggedSet.toTimedSet(type: ExerciseType) = TimedSet(
    reps = reps,
    weight = weight,
    unit = unit,
    done = isComplete,
    logId = id,
    label = if (type.usesWeight && type.usesReps) null else SetFormat.describe(this, type),
)

/** Formats a duration as H:MM:SS, or M:SS when under an hour. */
fun formatElapsed(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1000L)
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
