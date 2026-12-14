package com.fitnotesbetter.core.db

/**
 * SQL for the Room schema migrations from version 5 to 8. The app wraps each list in a
 * Room Migration. It lives in core so the SQL can be tested on plain JDBC.
 *
 * Room checks the column defaults too, so these statements never leave a SQL DEFAULT behind.
 * Columns that need a value for existing rows are copied in a table rebuild instead of ALTER TABLE.
 */
object RoomMigrations {

    /** v5 to v6: goals table. */
    val v5To6: List<String> = listOf(
        """CREATE TABLE IF NOT EXISTS `goals` (
            `id` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, `typeId` INTEGER NOT NULL,
            `weight` REAL NOT NULL, `reps` INTEGER NOT NULL, `unit` TEXT NOT NULL, `title` TEXT,
            `startDate` TEXT, `targetDate` TEXT, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`))""",
    )

    /**
     * v6 to v7: exercise type on exercises, and distance and duration on sets.
     * Existing exercises become weight-and-reps (type 0), and existing sets get zero distance and duration.
     */
    val v6To7: List<String> = listOf(
        """CREATE TABLE `exercises_new` (
            `id` INTEGER NOT NULL, `name` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `notes` TEXT,
            `isFavourite` INTEGER NOT NULL, `type` TEXT NOT NULL, PRIMARY KEY(`id`))""",
        """INSERT INTO `exercises_new` (`id`, `name`, `categoryId`, `notes`, `isFavourite`, `type`)
            SELECT `id`, `name`, `categoryId`, `notes`, `isFavourite`, 'WEIGHT_AND_REPS' FROM `exercises`""",
        "DROP TABLE `exercises`",
        "ALTER TABLE `exercises_new` RENAME TO `exercises`",
        """CREATE TABLE `sets_new` (
            `id` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, `date` TEXT NOT NULL, `weight` REAL NOT NULL,
            `unit` TEXT NOT NULL, `reps` INTEGER NOT NULL, `isComplete` INTEGER NOT NULL,
            `isPersonalRecord` INTEGER NOT NULL, `distance` REAL NOT NULL, `durationSeconds` INTEGER NOT NULL,
            PRIMARY KEY(`id`))""",
        """INSERT INTO `sets_new` (`id`, `exerciseId`, `date`, `weight`, `unit`, `reps`, `isComplete`,
            `isPersonalRecord`, `distance`, `durationSeconds`)
            SELECT `id`, `exerciseId`, `date`, `weight`, `unit`, `reps`, `isComplete`, `isPersonalRecord`, 0.0, 0
            FROM `sets`""",
        "DROP TABLE `sets`",
        "ALTER TABLE `sets_new` RENAME TO `sets`",
    )

    /** v7 to v8: optional weight unit per exercise. Nullable, so no rebuild is needed. */
    val v7To8: List<String> = listOf(
        "ALTER TABLE `exercises` ADD COLUMN `weightUnit` TEXT",
    )
}
