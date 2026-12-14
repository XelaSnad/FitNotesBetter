package com.fitnotesbetter.core.csv

import com.fitnotesbetter.core.model.WorkoutLog

/**
 * CSV for body measurement readings, one row per reading. Columns:
 *
 *   date,measurement,value,unit
 *
 * - date: ISO yyyy-MM-dd
 * - value: decimal number, in the unit of the measurement
 * - unit: cm, in or %
 *
 * Fields follow RFC 4180, the same as [WorkoutCsv].
 */
object MeasurementCsv {

    val HEADER = listOf("date", "measurement", "value", "unit")

    fun write(log: WorkoutLog): String {
        val types = log.measurementTypes.associateBy { it.id }
        val out = StringBuilder()
        with(WorkoutCsv) { out.appendRow(MeasurementCsv.HEADER) }
        log.measurementRecords
            .sortedWith(compareBy<com.fitnotesbetter.core.measure.MeasurementRecord> { it.date }.thenBy { it.typeId }.thenBy { it.id })
            .forEach { record ->
                val type = types[record.typeId] ?: return@forEach
                with(WorkoutCsv) {
                    out.appendRow(
                        listOf(
                            record.date.toString(),
                            type.name,
                            if (record.value % 1.0 == 0.0) record.value.toLong().toString() else record.value.toString(),
                            type.unit.symbol,
                        ),
                    )
                }
            }
        return out.toString()
    }
}
