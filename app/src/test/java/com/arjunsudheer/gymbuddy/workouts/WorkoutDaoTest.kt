package com.arjunsudheer.gymbuddy.workouts

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.arjunsudheer.gymbuddy.workouts.models.WorkoutType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WorkoutDaoTest {

    private lateinit var workoutDao: WorkoutDao
    private lateinit var db: WorkoutsDB

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, WorkoutsDB::class.java)
            .allowMainThreadQueries()
            .build()
        workoutDao = db.workoutDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `insert and get workouts for day`() = runBlocking {
        val workout = WorkoutEntity(
            dayOfWeek = "Monday",
            exerciseName = "Bench Press",
            sets = 3,
            reps = 10,
            weight = 60,
            type = WorkoutType.STRENGTH.dbKey
        )
        workoutDao.insertWorkout(workout)

        val workouts = workoutDao.getWorkoutsForDay("Monday").first()
        assertEquals(1, workouts.size)
        assertEquals("Bench Press", workouts[0].exerciseName)
        assertEquals("STRENGTH", workouts[0].type)
    }

    @Test
    fun `insert and retrieve cardio flexibility mindBody and other entries`() = runBlocking {
        workoutDao.insertWorkout(
            WorkoutEntity(
                dayOfWeek = "Wednesday",
                exerciseName = "Outdoor Run",
                durationMinutes = 30,
                distance = 3.1,
                distanceUnit = "mi",
                notes = "Easy pace",
                type = WorkoutType.CARDIO.dbKey
            )
        )
        workoutDao.insertWorkout(
            WorkoutEntity(
                dayOfWeek = "Wednesday",
                exerciseName = "Hamstring Stretch",
                durationMinutes = 15,
                targetArea = "Lower Body",
                type = WorkoutType.FLEXIBILITY.dbKey
            )
        )
        workoutDao.insertWorkout(
            WorkoutEntity(
                dayOfWeek = "Wednesday",
                exerciseName = "Vinyasa Flow",
                durationMinutes = 45,
                type = WorkoutType.MIND_BODY.dbKey
            )
        )
        workoutDao.insertWorkout(
            WorkoutEntity(
                dayOfWeek = "Wednesday",
                exerciseName = "Sauna",
                notes = "20 min post-run",
                type = WorkoutType.OTHER.dbKey
            )
        )

        val entries = workoutDao.getWorkoutsForDay("Wednesday").first()
        assertEquals(4, entries.size)
        val byType = entries.associateBy { it.type }
        assertEquals(3.1, byType.getValue("CARDIO").distance, 0.0)
        assertEquals("mi", byType.getValue("CARDIO").distanceUnit)
        assertEquals(30, byType.getValue("CARDIO").durationMinutes)
        assertEquals("Lower Body", byType.getValue("FLEXIBILITY").targetArea)
        assertEquals(45, byType.getValue("MIND_BODY").durationMinutes)
        assertEquals("20 min post-run", byType.getValue("OTHER").notes)
    }

    @Test
    fun `delete workout`() = runBlocking {
        val workout = WorkoutEntity(
            id = 1,
            dayOfWeek = "Monday",
            exerciseName = "Bench Press",
            type = WorkoutType.STRENGTH.dbKey
        )
        workoutDao.insertWorkout(workout)
        workoutDao.deleteWorkout(workout)

        val workouts = workoutDao.getWorkoutsForDay("Monday").first()
        assertTrue(workouts.isEmpty())
    }

    @Test
    fun `deleteAllWorkoutsForDay clears all workouts for that day`() = runBlocking {
        workoutDao.insertWorkout(WorkoutEntity(dayOfWeek = "Monday", exerciseName = "Ex 1"))
        workoutDao.insertWorkout(WorkoutEntity(dayOfWeek = "Monday", exerciseName = "Ex 2"))
        workoutDao.insertWorkout(WorkoutEntity(dayOfWeek = "Tuesday", exerciseName = "Ex 3"))

        workoutDao.deleteAllWorkoutsForDay("Monday")

        val mondayWorkouts = workoutDao.getWorkoutsForDay("Monday").first()
        val tuesdayWorkouts = workoutDao.getWorkoutsForDay("Tuesday").first()

        assertTrue(mondayWorkouts.isEmpty())
        assertEquals(1, tuesdayWorkouts.size)
    }

    @Test
    fun `migration 8 to 9 adds new columns and renames WEIGHT rows to STRENGTH`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null) // in-memory SQLite database
                .callback(object : SupportSQLiteOpenHelper.Callback(8) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE workouts (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                dayOfWeek TEXT NOT NULL,
                                exerciseName TEXT NOT NULL,
                                sets INTEGER NOT NULL,
                                reps INTEGER NOT NULL,
                                weight INTEGER NOT NULL,
                                weightUnit TEXT NOT NULL DEFAULT 'lbs',
                                notes TEXT NOT NULL,
                                type TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "INSERT INTO workouts (dayOfWeek, exerciseName, sets, reps, weight, weightUnit, notes, type) " +
                                "VALUES ('Monday', 'Squat', 5, 5, 225, 'lbs', 'Belt on', 'WEIGHT')"
                        )
                        db.execSQL(
                            "INSERT INTO workouts (dayOfWeek, exerciseName, sets, reps, weight, weightUnit, notes, type) " +
                                "VALUES ('Sunday', 'Rest Day', 0, 0, 0, 'lbs', '', 'REST')"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val sqliteDb = helper.writableDatabase
        try {
            WorkoutsDB.MIGRATION_8_9.migrate(sqliteDb)

            sqliteDb.query("SELECT exerciseName, type, durationMinutes, distance, distanceUnit, targetArea FROM workouts ORDER BY id").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Squat", cursor.getString(0))
                assertEquals("STRENGTH", cursor.getString(1))
                assertEquals(0, cursor.getInt(2))
                assertEquals(0.0, cursor.getDouble(3), 0.0)
                assertEquals("mi", cursor.getString(4))
                assertEquals("", cursor.getString(5))

                assertTrue(cursor.moveToNext())
                assertEquals("Rest Day", cursor.getString(0))
                assertEquals("REST", cursor.getString(1))
            }
        } finally {
            helper.close()
        }
    }

    @Test
    fun `updateWorkoutCompletion sets and clears completedWeekStart without altering other fields`() = runBlocking {
        workoutDao.insertWorkout(
            WorkoutEntity(
                dayOfWeek = "Monday",
                exerciseName = "Bench Press",
                sets = 4,
                reps = 8,
                weight = 185,
                weightUnit = "lbs",
                notes = "Paused",
                type = WorkoutType.STRENGTH.dbKey
            )
        )
        val inserted = workoutDao.getWorkoutsForDay("Monday").first().single()
        assertEquals(null, inserted.completedWeekStart)

        workoutDao.updateWorkoutCompletion(inserted.id, "2026-12-20")
        val completed = workoutDao.getWorkoutsForDay("Monday").first().single()
        assertEquals("2026-12-20", completed.completedWeekStart)
        assertEquals("Bench Press", completed.exerciseName)
        assertEquals(185, completed.weight)
        assertEquals(4, completed.sets)
        assertEquals(8, completed.reps)
        assertEquals("Paused", completed.notes)

        workoutDao.updateWorkoutCompletion(inserted.id, null)
        val reset = workoutDao.getWorkoutsForDay("Monday").first().single()
        assertEquals(null, reset.completedWeekStart)
    }

    @Test
    fun `migration 9 to 10 adds nullable completedWeekStart defaulting existing rows to null`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : SupportSQLiteOpenHelper.Callback(9) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE workouts (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                dayOfWeek TEXT NOT NULL,
                                exerciseName TEXT NOT NULL,
                                sets INTEGER NOT NULL,
                                reps INTEGER NOT NULL,
                                weight INTEGER NOT NULL,
                                weightUnit TEXT NOT NULL DEFAULT 'lbs',
                                durationMinutes INTEGER NOT NULL DEFAULT 0,
                                distance REAL NOT NULL DEFAULT 0.0,
                                distanceUnit TEXT NOT NULL DEFAULT 'mi',
                                targetArea TEXT NOT NULL DEFAULT '',
                                notes TEXT NOT NULL,
                                type TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "INSERT INTO workouts (dayOfWeek, exerciseName, sets, reps, weight, weightUnit, notes, type) " +
                                "VALUES ('Monday', 'Squat', 5, 5, 225, 'lbs', 'Belt on', 'STRENGTH')"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val sqliteDb = helper.writableDatabase
        try {
            WorkoutsDB.MIGRATION_9_10.migrate(sqliteDb)

            sqliteDb.query("SELECT exerciseName, completedWeekStart FROM workouts").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Squat", cursor.getString(0))
                assertTrue(cursor.isNull(1))
            }
        } finally {
            helper.close()
        }
    }
}
