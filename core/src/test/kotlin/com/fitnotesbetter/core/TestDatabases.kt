package com.fitnotesbetter.core

import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import java.util.zip.GZIPOutputStream

/**
 * Builds small synthetic FitNotes-style databases for tests. No real user data is used here.
 * The schema matches the FitNotes 25.1 tables in fitnotes-spec, with the columns that FitNotes
 * added later left out where a test asks for an older schema.
 */
object TestDatabases {

    fun createSqlite(withLaterColumns: Boolean = true): File {
        val file = Files.createTempFile("fn-test", ".fitnotes").toFile()
        file.deleteOnExit()
        DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use { conn ->
            conn.createStatement().use { st ->
                st.executeUpdate("CREATE TABLE Category(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, colour INTEGER NOT NULL DEFAULT 0, sort_order INTEGER NOT NULL DEFAULT 0)")
                st.executeUpdate("INSERT INTO Category(_id,name,colour,sort_order) VALUES (1,'Shoulders',-7453523,0),(2,'Chest',-4179669,1)")
                st.executeUpdate("CREATE TABLE exercise(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category_id INTEGER NOT NULL, exercise_type_id INTEGER NOT NULL DEFAULT 0, notes TEXT, weight_increment INTEGER, default_graph_id INTEGER, default_rest_time INTEGER, weight_unit_id INTEGER NOT NULL DEFAULT 0, is_favourite INTEGER NOT NULL DEFAULT 0)")
                st.executeUpdate("INSERT INTO exercise(_id,name,category_id,notes,is_favourite) VALUES (1,'Overhead Press',1,NULL,1),(2,'Bench, \"Flat\"',2,'Pause a beat',0)")
                val trainingLogColumns = if (withLaterColumns) {
                    ", unit INTEGER NOT NULL DEFAULT 0, is_personal_record INTEGER NOT NULL DEFAULT 0, is_complete INTEGER NOT NULL DEFAULT 0"
                } else ""
                st.executeUpdate("CREATE TABLE training_log (_id INTEGER PRIMARY KEY AUTOINCREMENT, exercise_id INTEGER NOT NULL, date DATE NOT NULL, metric_weight INTEGER NOT NULL, reps INTEGER NOT NULL$trainingLogColumns)")
                if (withLaterColumns) {
                    st.executeUpdate("INSERT INTO training_log(_id,exercise_id,date,metric_weight,reps,unit,is_personal_record,is_complete) VALUES (1,1,'2026-08-05',50,8,0,1,1),(2,1,'2026-08-05',50,7,0,0,1),(3,2,'2026-08-12',135,5,0,0,0)")
                } else {
                    st.executeUpdate("INSERT INTO training_log(_id,exercise_id,date,metric_weight,reps) VALUES (1,1,'2026-08-05',50,8),(2,2,'2026-08-12',135,5)")
                }
                st.executeUpdate("CREATE TABLE settings (_id INTEGER PRIMARY KEY AUTOINCREMENT, metric INTEGER NOT NULL DEFAULT 0)")
                st.executeUpdate("INSERT INTO settings(_id,metric) VALUES (1,1)")
                st.executeUpdate("CREATE TABLE WorkoutComment (_id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, comment TEXT NOT NULL)")
                st.executeUpdate("INSERT INTO WorkoutComment(date,comment) VALUES ('2026-08-05','Felt strong')")
                st.executeUpdate("CREATE TABLE BodyWeight (_id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, body_weight_metric REAL NOT NULL, body_fat REAL NOT NULL, comments TEXT)")
                st.executeUpdate("INSERT INTO BodyWeight(date,body_weight_metric,body_fat,comments) VALUES ('2026-08-06',81.4,0.0,NULL)")
                st.executeUpdate("CREATE TABLE Barbell (_id INTEGER PRIMARY KEY AUTOINCREMENT, weight REAL NOT NULL, unit INTEGER NOT NULL DEFAULT 0, exercise_id INTEGER NOT NULL DEFAULT 0)")
                st.executeUpdate("INSERT INTO Barbell(weight,unit,exercise_id) VALUES (20.0,0,0),(45.0,1,0)")
            }
        }
        return file
    }

    fun gzipped(source: File): File {
        val out = Files.createTempFile("fn-test", ".fitnotes.gz").toFile()
        out.deleteOnExit()
        GZIPOutputStream(out.outputStream()).use { gz -> source.inputStream().use { it.copyTo(gz) } }
        return out
    }
}

/** Adds routine and measurement tables with one row each, as FitNotes stores them. */
fun TestDatabases.addRoutinesAndMeasurements(file: java.io.File) {
    java.sql.DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use { conn ->
        conn.createStatement().use { st ->
            st.executeUpdate("CREATE TABLE Routine(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, notes TEXT)")
            st.executeUpdate("INSERT INTO Routine(_id,name,notes) VALUES (1,'Push Day',NULL)")
            st.executeUpdate("CREATE TABLE RoutineSection(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_id INTEGER NOT NULL, name TEXT NOT NULL, sort_order INTEGER NOT NULL DEFAULT '0')")
            st.executeUpdate("INSERT INTO RoutineSection(_id,routine_id,name,sort_order) VALUES (10,1,'Main',0)")
            st.executeUpdate("CREATE TABLE RoutineSectionExercise(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_section_id INTEGER NOT NULL, exercise_id INTEGER NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0, populate_sets_type INTEGER NOT NULL DEFAULT 0)")
            st.executeUpdate("INSERT INTO RoutineSectionExercise(_id,routine_section_id,exercise_id,sort_order) VALUES (20,10,1,0)")
            st.executeUpdate("CREATE TABLE RoutineSectionExerciseSet(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_section_exercise_id INTEGER NOT NULL, metric_weight INTEGER NOT NULL, reps INTEGER NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0, distance INTEGER NOT NULL DEFAULT 0, duration_seconds INTEGER NOT NULL DEFAULT 0, unit INTEGER NOT NULL DEFAULT 0)")
            st.executeUpdate("INSERT INTO RoutineSectionExerciseSet(routine_section_exercise_id,metric_weight,reps,sort_order) VALUES (20,60,8,0),(20,60,8,1),(20,60,6,2)")
            st.executeUpdate("CREATE TABLE MeasurementUnit (_id INTEGER PRIMARY KEY AUTOINCREMENT, type INTEGER NOT NULL DEFAULT 0, long_name TEXT NOT NULL, short_name TEXT NOT NULL)")
            st.executeUpdate("INSERT INTO MeasurementUnit(_id,type,long_name,short_name) VALUES (1,0,'',''),(2,1,'Kilograms','kgs'),(4,2,'Centimetres','cm'),(6,3,'Percent','%')")
            st.executeUpdate("CREATE TABLE Measurement (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, unit_id INTEGER NOT NULL DEFAULT 0, goal_type INTEGER NOT NULL DEFAULT 0, goal_value REAL NOT NULL DEFAULT 0, custom INTEGER NOT NULL DEFAULT 0, enabled INTEGER NOT NULL DEFAULT 0, sort_order INTEGER NOT NULL DEFAULT 0)")
            st.executeUpdate("INSERT INTO Measurement(_id,name,unit_id,custom,enabled) VALUES (1,'Bodyweight',2,0,1),(3,'Neck',4,0,0)")
            st.executeUpdate("CREATE TABLE MeasurementRecord (_id INTEGER PRIMARY KEY AUTOINCREMENT, measurement_id INTEGER NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, value REAL NOT NULL, comment TEXT)")
            st.executeUpdate("INSERT INTO MeasurementRecord(measurement_id,date,time,value) VALUES (3,'2026-12-01','08:00',38.5),(1,'2026-12-01','08:00',81.0)")
        }
    }
}
