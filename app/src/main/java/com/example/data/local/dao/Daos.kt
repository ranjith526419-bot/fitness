package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CustomMilestoneEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FoodItemEntity
import com.example.data.local.entity.FoodLogEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.local.entity.WaterLogEntity
import com.example.data.local.entity.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_items ORDER BY isCustom DESC, name ASC")
    fun getAllFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity): Long

    @Query("SELECT * FROM food_logs WHERE dateKey = :dateKey ORDER BY loggedAt DESC")
    fun getFoodLogsForDate(dateKey: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs ORDER BY loggedAt DESC")
    fun getAllFoodLogs(): Flow<List<FoodLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(log: FoodLogEntity): Long

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteFoodLogById(id: Long)

    @Query("DELETE FROM food_logs WHERE dateKey = :dateKey")
    suspend fun deleteFoodLogsForDate(dateKey: String)
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY loggedAt DESC")
    fun getWaterLogsForDate(dateKey: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY loggedAt DESC")
    fun getAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLogById(id: Long)

    @Query("DELETE FROM water_logs WHERE dateKey = :dateKey")
    suspend fun deleteWaterLogsForDate(dateKey: String)
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Query("SELECT * FROM workout_logs WHERE dateKey = :dateKey ORDER BY loggedAt DESC")
    fun getWorkoutLogsForDate(dateKey: String): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs ORDER BY loggedAt DESC")
    fun getAllWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLogById(id: Long)

    @Query("DELETE FROM workout_logs WHERE dateKey = :dateKey")
    suspend fun deleteWorkoutLogsForDate(dateKey: String)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM custom_milestones ORDER BY isCompleted ASC, createdAt DESC")
    fun getCustomMilestones(): Flow<List<CustomMilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomMilestone(milestone: CustomMilestoneEntity): Long

    @Update
    suspend fun updateCustomMilestone(milestone: CustomMilestoneEntity)

    @Query("DELETE FROM custom_milestones WHERE id = :id")
    suspend fun deleteCustomMilestoneById(id: Long)
}
