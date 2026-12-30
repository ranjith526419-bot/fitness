package com.example.data.repository

import com.example.data.local.SeedData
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
import kotlinx.coroutines.flow.Flow

class FitTrackRepository(
    private val foodDao: FoodDao,
    private val waterDao: WaterDao,
    private val workoutDao: WorkoutDao,
    private val profileDao: ProfileDao
) {
    val allFoods: Flow<List<FoodItemEntity>> = foodDao.getAllFoods()
    val allFoodLogs: Flow<List<FoodLogEntity>> = foodDao.getAllFoodLogs()
    val allWaterLogs: Flow<List<WaterLogEntity>> = waterDao.getAllWaterLogs()
    val allExercises: Flow<List<ExerciseEntity>> = workoutDao.getAllExercises()
    val allWorkoutLogs: Flow<List<WorkoutLogEntity>> = workoutDao.getAllWorkoutLogs()
    val profile: Flow<UserProfileEntity?> = profileDao.getProfile()
    val customMilestones: Flow<List<CustomMilestoneEntity>> = profileDao.getCustomMilestones()

    suspend fun ensureSeeded() {
        if (foodDao.getFoodCount() == 0) {
            foodDao.insertFoods(SeedData.defaultFoods)
        }
        if (workoutDao.getExerciseCount() == 0) {
            workoutDao.insertExercises(SeedData.defaultExercises)
        }
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(UserProfileEntity())
        }
    }

    suspend fun addCustomFood(food: FoodItemEntity): Long = foodDao.insertFood(food)

    suspend fun logFood(log: FoodLogEntity): Long = foodDao.insertFoodLog(log)

    suspend fun deleteFoodLog(id: Long) = foodDao.deleteFoodLogById(id)

    suspend fun logWater(dateKey: String, amountMl: Int): Long =
        waterDao.insertWaterLog(WaterLogEntity(dateKey = dateKey, amountMl = amountMl))

    suspend fun deleteWaterLog(id: Long) = waterDao.deleteWaterLogById(id)

    suspend fun logWorkout(log: WorkoutLogEntity): Long = workoutDao.insertWorkoutLog(log)

    suspend fun deleteWorkoutLog(id: Long) = workoutDao.deleteWorkoutLogById(id)

    suspend fun saveProfile(profile: UserProfileEntity) = profileDao.upsertProfile(profile)

    suspend fun addCustomMilestone(title: String, targetLabel: String, category: String): Long =
        profileDao.insertCustomMilestone(
            CustomMilestoneEntity(
                title = title,
                targetLabel = targetLabel,
                category = category
            )
        )

    suspend fun toggleCustomMilestone(milestone: CustomMilestoneEntity) =
        profileDao.updateCustomMilestone(milestone.copy(isCompleted = !milestone.isCompleted))

    suspend fun deleteCustomMilestone(id: Long) = profileDao.deleteCustomMilestoneById(id)

    suspend fun clearLogsForDate(dateKey: String) {
        foodDao.deleteFoodLogsForDate(dateKey)
        waterDao.deleteWaterLogsForDate(dateKey)
        workoutDao.deleteWorkoutLogsForDate(dateKey)
    }
}
