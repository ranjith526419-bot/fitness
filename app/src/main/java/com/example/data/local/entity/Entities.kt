package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatsG: Double,
    val isCustom: Boolean = false
)

@Entity(tableName = "food_logs")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mealType: String,
    val foodName: String,
    val servingMultiplier: Double,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatsG: Double,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val amountMl: Int,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val difficulty: String,
    val equipment: String,
    val targetMuscles: String,
    val instructions: String,
    val defaultSets: Int,
    val defaultReps: Int,
    val caloriesPerSet: Int
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val setsCompleted: Int,
    val repsPerSet: Int,
    val weightKg: Double,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val notes: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 26,
    val fitnessGoal: String = "Build Lean Muscle",
    val interestsCsv: String = "Strength Training,HIIT,Running",
    val activityLevel: String = "Moderately Active",
    val preferredWorkoutTime: String = "Morning",
    val dailyCalorieGoal: Int = 2200,
    val dailyProteinGoalG: Int = 150,
    val dailyCarbsGoalG: Int = 240,
    val dailyFatsGoalG: Int = 70,
    val dailyWaterGoalMl: Int = 2750,
    val weeklyWorkoutGoal: Int = 4
)

@Entity(tableName = "custom_milestones")
data class CustomMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetLabel: String,
    val category: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
