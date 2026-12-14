package com.fitnotesbetter.core.db

import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals

class RoomMigrationsTest {

    /** Columns as "name:type:notnull:pk" from PRAGMA table_info, with no default. */
    private fun columns(table: String, conn: java.sql.Connection): List<String> {
        val out = mutableListOf<String>()
        conn.createStatement().use { st ->
            st.executeQuery("PRAGMA table_info(`$table`)").use { rs ->
                while (rs.next()) {
                    check(rs.getString("dflt_value") == null) { "$table.${rs.getString("name")} has a SQL default" }
                    out += "${rs.getString("name")}:${rs.getString("type")}:${rs.getInt("notnull")}:${rs.getInt("pk")}"
                }
            }
        }
        return out
    }

    private fun run(conn: java.sql.Connection, statements: List<String>) {
        conn.createStatement().use { st -> statements.forEach { st.executeUpdate(it) } }
    }

    @Test
    fun `migrating from v5 keeps rows and produces the v8 schema`() {
        DriverManager.getConnection("jdbc:sqlite::memory:").use { conn ->
            run(conn, listOf(
                "CREATE TABLE `exercises` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `notes` TEXT, `isFavourite` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                "CREATE TABLE `sets` (`id` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, `date` TEXT NOT NULL, `weight` REAL NOT NULL, `unit` TEXT NOT NULL, `reps` INTEGER NOT NULL, `isComplete` INTEGER NOT NULL, `isPersonalRecord` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                "INSERT INTO `exercises` VALUES (1,'Squat',2,'deep',1)",
                "INSERT INTO `sets` VALUES (1,1,'2026-12-01',100.0,'kg',5,1,0)",
            ))
            run(conn, RoomMigrations.v5To6)
            run(conn, RoomMigrations.v6To7)
            run(conn, RoomMigrations.v7To8)

            assertEquals(
                listOf("id:INTEGER:1:1", "name:TEXT:1:0", "categoryId:INTEGER:1:0", "notes:TEXT:0:0",
                    "isFavourite:INTEGER:1:0", "type:TEXT:1:0", "weightUnit:TEXT:0:0"),
                columns("exercises", conn),
            )
            assertEquals(
                listOf("id:INTEGER:1:1", "exerciseId:INTEGER:1:0", "date:TEXT:1:0", "weight:REAL:1:0",
                    "unit:TEXT:1:0", "reps:INTEGER:1:0", "isComplete:INTEGER:1:0",
                    "isPersonalRecord:INTEGER:1:0", "distance:REAL:1:0", "durationSeconds:INTEGER:1:0"),
                columns("sets", conn),
            )
            assertEquals(
                listOf("id:INTEGER:1:1", "exerciseId:INTEGER:1:0", "typeId:INTEGER:1:0", "weight:REAL:1:0",
                    "reps:INTEGER:1:0", "unit:TEXT:1:0", "title:TEXT:0:0", "startDate:TEXT:0:0",
                    "targetDate:TEXT:0:0", "sortOrder:INTEGER:1:0"),
                columns("goals", conn),
            )
            conn.createStatement().use { st ->
                st.executeQuery("SELECT name, notes, type, weightUnit FROM exercises WHERE id = 1").use { rs ->
                    rs.next()
                    assertEquals("Squat", rs.getString(1))
                    assertEquals("deep", rs.getString(2))
                    assertEquals("WEIGHT_AND_REPS", rs.getString(3))
                    assertEquals(null, rs.getString(4))
                }
                st.executeQuery("SELECT reps, distance, durationSeconds FROM sets WHERE id = 1").use { rs ->
                    rs.next()
                    assertEquals(5, rs.getInt(1))
                    assertEquals(0.0, rs.getDouble(2))
                    assertEquals(0, rs.getInt(3))
                }
            }
        }
    }
}
