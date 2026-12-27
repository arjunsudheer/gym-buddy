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
import com.arjunsudheer.gymbuddy.workouts.models.DistanceUnits
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import com.arjunsudheer.gymbuddy.workouts.models.WorkoutType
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
 * @property durationMinutes Optional duration in whole minutes (`0` when omitted).
 * @property distance Optional cardio distance in [distanceUnit] (`0.0` when omitted).
 * @property distanceUnit Unit for [distance], typically `"mi"`, `"km"`, or `"m"`.
 * @property targetArea Optional target body area for flexibility/mobility workouts.
 * @property notes Optional free-form user notes.
 * @property type Entry discriminator matching [WorkoutType.dbKey].
 * @property completedWeekStart Sunday date (`"yyyy-MM-dd"`) of the week this workout was
 *   completed, or `null` when incomplete.
 */
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String,
    val exerciseName: String = "",
    val sets: Int = 0,
    val reps: Int = 0,
    val weight: Int = 0,
    val weightUnit: String = WeightUnits.DEFAULT,
    val durationMinutes: Int = 0,
    val distance: Double = 0.0,
    val distanceUnit: String = DistanceUnits.DEFAULT,
    val targetArea: String = "",
    val notes: String = "",
    val type: String = WorkoutType.STRENGTH.dbKey,
    val completedWeekStart: String? = null,
)

/**
 * Data access object for reading and modifying rows in the `workouts` table.
 */
@Dao
interface WorkoutDao {
    /**
     * Inserts a workout row, replacing any existing row with the same [WorkoutEntity.id].
     *
     * Because [OnConflictStrategy.REPLACE] is used, this method also handles updates.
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

    /**
     * Updates completion state for the row with [id] without modifying other exercise fields.
     *
     * @param id Primary key of the workout row to update.
     * @param completedWeekStart Sunday date (`"yyyy-MM-dd"`) when completed, or `null` when incomplete.
     */
    @Query("UPDATE workouts SET completedWeekStart = :completedWeekStart WHERE id = :id")
    suspend fun updateWorkoutCompletion(id: Int, completedWeekStart: String?)
}

/**
 * Singleton Room database storing scheduled workouts across days of the week.
 */
@Database(entities = [WorkoutEntity::class], version = 10, exportSchema = false)
abstract class WorkoutsDB : RoomDatabase() {
    /**
     * Returns the DAO for querying and mutating the `workouts` table.
     */
    abstract fun workoutDao(): WorkoutDao

    companion object {
        // Default existing rows to "lbs" so pre-v8 records remain valid NOT NULL values.
        internal val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN weightUnit TEXT NOT NULL DEFAULT 'lbs'")
            }
        }

        // Add columns for Cardio, Flexibility / Mobility, and Mind / Body and rename legacy
        // "WEIGHT" type discriminator values to "STRENGTH".
        internal val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workouts ADD COLUMN distance REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE workouts ADD COLUMN distanceUnit TEXT NOT NULL DEFAULT 'mi'")
                db.execSQL("ALTER TABLE workouts ADD COLUMN targetArea TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE workouts SET type = 'STRENGTH' WHERE type = 'WEIGHT'")
            }
        }

        // Nullable column keeps pre-v10 rows incomplete until the user swipes to complete them.
        internal val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN completedWeekStart TEXT")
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
                    .addMigrations(MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
