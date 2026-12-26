package com.arjunsudheer.gymbuddy.workouts

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Room entity representing a single scheduled workout entry or rest day marker.
 *
 * @property id Auto-generated primary key.
 * @property dayOfWeek Full weekday name (e.g., `"Monday"`, `"Tuesday"`).
 * @property exerciseName Display name of the exercise, or `"Rest Day"` for rest entries.
 * @property sets Number of sets (expected in `0..100`).
 * @property reps Number of repetitions per set (expected in `0..100`).
 * @property weight Target weight value in [weightUnit] (expected in `0..2000` lbs or `0..907` kg).
 * @property weightUnit Unit for [weight], typically `"lbs"` or `"kg"`.
 * @property notes Optional free-form user notes.
 * @property type Entry discriminator: `"WEIGHT"` for a lift or `"REST"` for a rest day.
 */
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String,
    var exerciseName: String = "",
    var sets: Int = 0,
    var reps: Int = 0,
    var weight: Int = 0,
    var weightUnit: String = "lbs",
    var notes: String = "",
    var type: String = "WEIGHT",
)

/**
 * Data access object for reading and modifying rows in the `workouts` table.
 */
@Dao
interface WorkoutDao {
    /**
     * Inserts a workout row, replacing any existing row with the same [WorkoutEntity.id].
     *
     * Because [OnConflictStrategy.REPLACE] is used, this method also handles updates. On newly
     * created databases, inserts are validated by the `validate_workout_bounds` SQLite trigger.
     *
     * @param workout The workout or rest-day entity to persist.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity)

    /**
     * Deletes the row matching [workout]'s primary key ([WorkoutEntity.id]).
     *
     * @param workout Entity identifying the row to remove.
     */
    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    /**
     * Deletes all workout and rest-day entries scheduled for [day].
     *
     * @param day Full weekday name (e.g., `"Monday"`).
     */
    @Query("DELETE FROM workouts WHERE dayOfWeek = :day")
    suspend fun deleteAllWorkoutsForDay(day: String)

    /**
     * Observes all workout entries for [day], ordered with the most recently inserted first.
     *
     * @param day Full weekday name (e.g., `"Monday"`).
     * @return A [Flow] emitting the updated list whenever the day's rows change.
     */
    @Query("SELECT * FROM workouts WHERE dayOfWeek = :day ORDER BY id DESC")
    fun getWorkoutsForDay(day: String): Flow<List<WorkoutEntity>>
}

/**
 * Singleton Room database storing scheduled workouts across days of the week.
 */
@Database(entities = [WorkoutEntity::class], version = 8, exportSchema = false)
abstract class WorkoutsDB : RoomDatabase() {
    /**
     * Returns the DAO for querying and mutating the `workouts` table.
     */
    abstract fun workoutDao(): WorkoutDao

    companion object {
        // Default existing rows to "lbs" so pre-v8 records remain valid NOT NULL values.
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN weightUnit TEXT NOT NULL DEFAULT 'lbs'")
            }
        }

        @Volatile
        private var INSTANCE: WorkoutsDB? = null

        /**
         * Returns the process-wide [WorkoutsDB] instance, creating it lazily on first access.
         *
         * @param context Any context; [Context.getApplicationContext] is retained to avoid leaking
         *   an Activity or View context.
         */
        fun getDatabase(context: Context): WorkoutsDB {
            // Double-checked locking avoids synchronizing on every read after initialization.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkoutsDB::class.java,
                    "workout_database"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Room annotations cannot express CHECK constraints, so enforce upper
                            // bounds with a BEFORE INSERT trigger (OnConflictStrategy.REPLACE also
                            // fires this trigger). Caveat: onCreate does not run for migrated DBs,
                            // and the raw weight cap of 2000 does not vary by weightUnit (the UI
                            // applies a stricter 907 cap for kg).
                            db.execSQL("""
                                CREATE TRIGGER IF NOT EXISTS validate_workout_bounds
                                BEFORE INSERT ON workouts
                                FOR EACH ROW
                                BEGIN
                                    SELECT CASE
                                        WHEN NEW.sets > 100 THEN RAISE(ABORT, 'Sets cannot exceed 100')
                                        WHEN NEW.reps > 100 THEN RAISE(ABORT, 'Reps cannot exceed 100')
                                        WHEN NEW.weight > 2000 THEN RAISE(ABORT, 'Weight cannot exceed 2000')
                                    END;
                                END;
                            """.trimIndent())
                        }
                    })
                    .addMigrations(MIGRATION_7_8)
                    // Schema bumps without an explicit Migration wipe local workout data.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
