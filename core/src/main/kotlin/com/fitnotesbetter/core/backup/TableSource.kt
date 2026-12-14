package com.fitnotesbetter.core.backup

/**
 * Read-only access to the tables of a FitNotes database.
 * Kept small so the Android app can implement it on top of android.database.sqlite.
 */
interface TableSource {
    /** Column names of [table], or an empty set when the table does not exist. */
    fun columns(table: String): Set<String>

    /** Every row of [table] as column name to value. Empty when the table does not exist. */
    fun rows(table: String): List<Map<String, Any?>>
}
