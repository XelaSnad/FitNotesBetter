package com.fitnotesbetter.core.format

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.LoggedSet

/** One line describing a set, using only the fields its exercise type logs. */
object SetFormat {

    fun describe(set: LoggedSet, type: ExerciseType): String {
        val parts = mutableListOf<String>()
        if (type.usesWeight || type.usesReps) {
            // An optional weight that was left blank is stored as 0, so it is not shown.
            val showWeight = type.usesWeight && (set.weight > 0 || !type.weightOptional)
            val weight = if (showWeight) "${WorkoutAnalysis.formatWeight(set.weight)} ${set.unit.symbol}" else null
            val reps = if (type.usesReps) "${set.reps}" else null
            parts += listOfNotNull(weight, reps?.let { if (weight != null) "x $it" else "$it reps" }).joinToString(" ")
        }
        if (type.usesDistance && set.distance > 0) {
            // The unit of FitNotes' distance is not verified yet, so the number is shown as stored.
            parts += "distance ${WorkoutAnalysis.formatWeight(set.distance)}"
        }
        if (type.usesTime && set.durationSeconds > 0) {
            parts += formatDuration(set.durationSeconds)
        }
        return parts.joinToString(", ").ifEmpty { "No value" }
    }

    /** m:ss under an hour, otherwise h:mm:ss. */
    fun formatDuration(totalSeconds: Int): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }
}
