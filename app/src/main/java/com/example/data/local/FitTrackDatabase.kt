package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.FoodDao
import com.example.data.local.dao.ProfileDao
import com.example.data.local.dao.WaterDao
import com.example.data.local.dao.WorkoutDao
import com.example.data.local.entity.CustomMilestoneEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FoodItemEntity
import com.example.data.local.entity.FoodLogEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.local.entity.WaterLogEntity
import com.example.data.local.entity.WorkoutLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        FoodItemEntity::class,
        FoodLogEntity::class,
        WaterLogEntity::class,
        ExerciseEntity::class,
        WorkoutLogEntity::class,
        UserProfileEntity::class,
        CustomMilestoneEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitTrackDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun waterDao(): WaterDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: FitTrackDatabase? = null

        fun getInstance(context: Context): FitTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitTrackDatabase::class.java,
                    "fittrack_database"
                )
                    .addCallback(SeedCallback())
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            appScope.launch {
                INSTANCE?.let { database ->
                    if (database.foodDao().getFoodCount() == 0) {
                        database.foodDao().insertFoods(SeedData.defaultFoods)
                    }
                    if (database.workoutDao().getExerciseCount() == 0) {
                        database.workoutDao().insertExercises(SeedData.defaultExercises)
                    }
                    if (database.profileDao().getProfileOnce() == null) {
                        database.profileDao().upsertProfile(UserProfileEntity())
                    }
                }
            }
        }
    }
}
