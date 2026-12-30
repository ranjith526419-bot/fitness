package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CustomMilestoneEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FoodItemEntity
import com.example.data.local.entity.FoodLogEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.local.entity.WaterLogEntity
import com.example.data.local.entity.WorkoutLogEntity
import com.example.data.repository.FitTrackRepository
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class AppDestination(val label: String) {
    HOME("Home"),
    NUTRITION("Nutrition"),
    WORKOUT("Workout"),
    PROFILE("Profile")
}

data class DailySummary(
    val dateKey: String,
    val dayLabel: String,
    val caloriesConsumed: Int,
    val caloriesBurned: Int,
    val waterMl: Int,
    val workoutSets: Int,
    val workoutCount: Int
)

data class MilestoneProgress(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val unit: String,
    val category: String
) {
    val fraction: Float
        get() = if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val isUnlocked: Boolean
        get() = current >= target
}

data class FitTrackUiState(
    val isLoaded: Boolean = false,
    val selectedDateKey: String = DateUtils.todayKey(),
    val profile: UserProfileEntity = UserProfileEntity(),
    val foodCatalog: List<FoodItemEntity> = emptyList(),
    val exerciseCatalog: List<ExerciseEntity> = emptyList(),
    val todayFoodLogs: List<FoodLogEntity> = emptyList(),
    val todayWaterLogs: List<WaterLogEntity> = emptyList(),
    val todayWorkoutLogs: List<WorkoutLogEntity> = emptyList(),
    val allWorkoutLogs: List<WorkoutLogEntity> = emptyList(),
    val customMilestones: List<CustomMilestoneEntity> = emptyList(),
    val caloriesConsumed: Int = 0,
    val proteinConsumedG: Double = 0.0,
    val carbsConsumedG: Double = 0.0,
    val fatsConsumedG: Double = 0.0,
    val waterConsumedMl: Int = 0,
    val caloriesBurned: Int = 0,
    val totalSetsToday: Int = 0,
    val totalRepsToday: Int = 0,
    val workoutMinutesToday: Int = 0,
    val muscleGroupsToday: List<String> = emptyList(),
    val weeklySummaries: List<DailySummary> = emptyList(),
    val workoutsThisWeek: Int = 0,
    val workoutStreakDays: Int = 0,
    val consistencyPercent: Int = 0,
    val totalWorkoutsAllTime: Int = 0,
    val totalMealsAllTime: Int = 0,
    val totalSetsAllTime: Int = 0,
    val milestones: List<MilestoneProgress> = emptyList(),
    val errorMessage: String? = null
)

private data class LogsBundle(
    val foodLogs: List<FoodLogEntity>,
    val waterLogs: List<WaterLogEntity>,
    val workoutLogs: List<WorkoutLogEntity>
)

private data class CatalogBundle(
    val foods: List<FoodItemEntity>,
    val exercises: List<ExerciseEntity>,
    val profile: UserProfileEntity,
    val customMilestones: List<CustomMilestoneEntity>
)

class FitTrackViewModel(
    private val repository: FitTrackRepository
) : ViewModel() {

    private val selectedDateKey = MutableStateFlow(DateUtils.todayKey())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val logsFlow = combine(
        repository.allFoodLogs,
        repository.allWaterLogs,
        repository.allWorkoutLogs
    ) { foodLogs, waterLogs, workoutLogs ->
        LogsBundle(foodLogs, waterLogs, workoutLogs)
    }

    private val catalogFlow = combine(
        repository.allFoods,
        repository.allExercises,
        repository.profile,
        repository.customMilestones
    ) { foods, exercises, profile, customMilestones ->
        CatalogBundle(
            foods = foods,
            exercises = exercises,
            profile = profile ?: UserProfileEntity(),
            customMilestones = customMilestones
        )
    }

    val uiState: StateFlow<FitTrackUiState> = combine(
        selectedDateKey,
        logsFlow,
        catalogFlow
    ) { dateKey, logs, catalog ->
        buildUiState(dateKey, logs, catalog)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FitTrackUiState()
    )

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (e: Exception) {
                _events.emit("Database setup error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun selectPreviousDay() {
        selectedDateKey.value = DateUtils.offsetDateKey(selectedDateKey.value, -1)
    }

    fun selectNextDay() {
        val next = DateUtils.offsetDateKey(selectedDateKey.value, 1)
        if (next <= DateUtils.todayKey()) {
            selectedDateKey.value = next
        }
    }

    fun selectToday() {
        selectedDateKey.value = DateUtils.todayKey()
    }

    fun logFood(
        food: FoodItemEntity,
        mealType: String,
        servingMultiplier: Double
    ) {
        if (servingMultiplier <= 0.0) {
            emitSafe("Serving size must be greater than zero.")
            return
        }
        viewModelScope.launch {
            try {
                val entry = FoodLogEntity(
                    dateKey = selectedDateKey.value,
                    mealType = mealType,
                    foodName = food.name,
                    servingMultiplier = servingMultiplier,
                    servingLabel = food.servingLabel,
                    calories = (food.calories * servingMultiplier).roundToInt(),
                    proteinG = (food.proteinG * servingMultiplier * 10).roundToInt() / 10.0,
                    carbsG = (food.carbsG * servingMultiplier * 10).roundToInt() / 10.0,
                    fatsG = (food.fatsG * servingMultiplier * 10).roundToInt() / 10.0
                )
                repository.logFood(entry)
                _events.emit("Logged ${food.name} to $mealType")
            } catch (e: Exception) {
                _events.emit("Could not save food log: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun addCustomFoodAndOptionallyLog(
        name: String,
        category: String,
        servingLabel: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatsG: Double,
        logImmediately: Boolean,
        mealType: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || calories < 0) {
            emitSafe("Enter a valid food name and non-negative calories.")
            return
        }
        viewModelScope.launch {
            try {
                val item = FoodItemEntity(
                    name = cleanName,
                    category = category,
                    servingLabel = servingLabel.ifBlank { "1 serving" },
                    calories = calories,
                    proteinG = proteinG.coerceAtLeast(0.0),
                    carbsG = carbsG.coerceAtLeast(0.0),
                    fatsG = fatsG.coerceAtLeast(0.0),
                    isCustom = true
                )
                repository.addCustomFood(item)
                if (logImmediately) {
                    repository.logFood(
                        FoodLogEntity(
                            dateKey = selectedDateKey.value,
                            mealType = mealType,
                            foodName = item.name,
                            servingMultiplier = 1.0,
                            servingLabel = item.servingLabel,
                            calories = item.calories,
                            proteinG = item.proteinG,
                            carbsG = item.carbsG,
                            fatsG = item.fatsG
                        )
                    )
                    _events.emit("Added & logged $cleanName")
                } else {
                    _events.emit("Saved $cleanName to your food database")
                }
            } catch (e: Exception) {
                _events.emit("Could not add custom food: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun deleteFoodLog(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteFoodLog(id)
                _events.emit("Meal entry removed")
            } catch (e: Exception) {
                _events.emit("Could not delete entry")
            }
        }
    }

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        viewModelScope.launch {
            try {
                repository.logWater(selectedDateKey.value, amountMl)
                _events.emit("+${amountMl} ml water added")
            } catch (e: Exception) {
                _events.emit("Could not log water intake")
            }
        }
    }

    fun undoLastWater() {
        val last = uiState.value.todayWaterLogs.firstOrNull() ?: return
        viewModelScope.launch {
            try {
                repository.deleteWaterLog(last.id)
                _events.emit("Removed ${last.amountMl} ml entry")
            } catch (e: Exception) {
                _events.emit("Could not undo water entry")
            }
        }
    }

    fun logWorkout(
        exercise: ExerciseEntity,
        sets: Int,
        reps: Int,
        weightKg: Double,
        durationMinutes: Int,
        notes: String
    ) {
        if (sets <= 0 || reps <= 0) {
            emitSafe("Sets and reps must be at least 1.")
            return
        }
        viewModelScope.launch {
            try {
                val calories = (sets * exercise.caloriesPerSet + (durationMinutes * 2)).coerceAtLeast(10)
                val log = WorkoutLogEntity(
                    dateKey = selectedDateKey.value,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    muscleGroup = exercise.muscleGroup,
                    setsCompleted = sets,
                    repsPerSet = reps,
                    weightKg = weightKg.coerceAtLeast(0.0),
                    durationMinutes = durationMinutes.coerceAtLeast(1),
                    caloriesBurned = calories,
                    notes = notes.trim()
                )
                repository.logWorkout(log)
                _events.emit("Logged $sets × $reps ${exercise.name}")
            } catch (e: Exception) {
                _events.emit("Could not save workout: ${e.localizedMessage ?: "Try again"}")
            }
        }
    }

    fun deleteWorkoutLog(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteWorkoutLog(id)
                _events.emit("Workout log removed")
            } catch (e: Exception) {
                _events.emit("Could not delete workout log")
            }
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        val cleanName = profile.name.trim()
        if (cleanName.isEmpty()) {
            emitSafe("Name cannot be empty.")
            return
        }
        viewModelScope.launch {
            try {
                repository.saveProfile(
                    profile.copy(
                        id = 1,
                        name = cleanName,
                        age = profile.age.coerceIn(10, 120),
                        dailyCalorieGoal = profile.dailyCalorieGoal.coerceIn(800, 7000),
                        dailyProteinGoalG = profile.dailyProteinGoalG.coerceIn(20, 400),
                        dailyCarbsGoalG = profile.dailyCarbsGoalG.coerceIn(20, 800),
                        dailyFatsGoalG = profile.dailyFatsGoalG.coerceIn(15, 250),
                        dailyWaterGoalMl = profile.dailyWaterGoalMl.coerceIn(500, 8000),
                        weeklyWorkoutGoal = profile.weeklyWorkoutGoal.coerceIn(1, 14)
                    )
                )
                _events.emit("Profile saved locally")
            } catch (e: Exception) {
                _events.emit("Could not save profile")
            }
        }
    }

    fun toggleInterest(interest: String) {
        val current = uiState.value.profile
        val list = current.interestsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        if (!list.add(interest)) {
            list.remove(interest)
        }
        viewModelScope.launch {
            try {
                repository.saveProfile(current.copy(interestsCsv = list.joinToString(",")))
            } catch (e: Exception) {
                _events.emit("Could not update interests")
            }
        }
    }

    fun addCustomMilestone(title: String, targetLabel: String, category: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            emitSafe("Please enter a milestone title.")
            return
        }
        viewModelScope.launch {
            try {
                repository.addCustomMilestone(
                    title = cleanTitle,
                    targetLabel = targetLabel.trim().ifEmpty { "Personal goal" },
                    category = category
                )
                _events.emit("Milestone added")
            } catch (e: Exception) {
                _events.emit("Could not add milestone")
            }
        }
    }

    fun toggleCustomMilestone(milestone: CustomMilestoneEntity) {
        viewModelScope.launch {
            try {
                repository.toggleCustomMilestone(milestone)
            } catch (e: Exception) {
                _events.emit("Could not update milestone")
            }
        }
    }

    fun deleteCustomMilestone(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteCustomMilestone(id)
                _events.emit("Milestone removed")
            } catch (e: Exception) {
                _events.emit("Could not delete milestone")
            }
        }
    }

    fun clearSelectedDateLogs() {
        val date = selectedDateKey.value
        viewModelScope.launch {
            try {
                repository.clearLogsForDate(date)
                _events.emit("Cleared logs for ${DateUtils.friendlyDateLabel(date)}")
            } catch (e: Exception) {
                _events.emit("Could not clear daily logs")
            }
        }
    }

    private fun emitSafe(message: String) {
        viewModelScope.launch { _events.emit(message) }
    }

    private fun buildUiState(
        dateKey: String,
        logs: LogsBundle,
        catalog: CatalogBundle
    ): FitTrackUiState {
        val todayFoods = logs.foodLogs.filter { it.dateKey == dateKey }
        val todayWaters = logs.waterLogs.filter { it.dateKey == dateKey }
        val todayWorkouts = logs.workoutLogs.filter { it.dateKey == dateKey }

        val caloriesConsumed = todayFoods.sumOf { it.calories }
        val proteinConsumed = todayFoods.sumOf { it.proteinG }
        val carbsConsumed = todayFoods.sumOf { it.carbsG }
        val fatsConsumed = todayFoods.sumOf { it.fatsG }
        val waterConsumedMl = todayWaters.sumOf { it.amountMl }
        val caloriesBurned = todayWorkouts.sumOf { it.caloriesBurned }
        val totalSetsToday = todayWorkouts.sumOf { it.setsCompleted }
        val totalRepsToday = todayWorkouts.sumOf { it.setsCompleted * it.repsPerSet }
        val workoutMinutesToday = todayWorkouts.sumOf { it.durationMinutes }
        val muscleGroupsToday = todayWorkouts.map { it.muscleGroup }.distinct()

        val last7Keys = DateUtils.lastNDaysKeys(7, DateUtils.todayKey())
        val weeklySummaries = last7Keys.map { key ->
            val dayFoods = logs.foodLogs.filter { it.dateKey == key }
            val dayWaters = logs.waterLogs.filter { it.dateKey == key }
            val dayWorkouts = logs.workoutLogs.filter { it.dateKey == key }
            DailySummary(
                dateKey = key,
                dayLabel = DateUtils.shortDayLabel(key),
                caloriesConsumed = dayFoods.sumOf { it.calories },
                caloriesBurned = dayWorkouts.sumOf { it.caloriesBurned },
                waterMl = dayWaters.sumOf { it.amountMl },
                workoutSets = dayWorkouts.sumOf { it.setsCompleted },
                workoutCount = dayWorkouts.size
            )
        }

        val activeWorkoutDaysThisWeek = weeklySummaries.count { it.workoutCount > 0 }
        val workoutGoal = catalog.profile.weeklyWorkoutGoal.coerceAtLeast(1)
        val consistencyPercent = ((activeWorkoutDaysThisWeek.toFloat() / workoutGoal) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        // Streak calculation ending today (or yesterday if today hasn't been logged yet)
        val workoutDates = logs.workoutLogs.map { it.dateKey }.toSet()
        val anyActivityDates = workoutDates +
            logs.foodLogs.map { it.dateKey }.toSet() +
            logs.waterLogs.map { it.dateKey }.toSet()

        val streakDays = calculateStreak(workoutDates.ifEmpty { anyActivityDates })

        val totalWorkoutsAllTime = logs.workoutLogs.size
        val totalMealsAllTime = logs.foodLogs.size
        val totalSetsAllTime = logs.workoutLogs.sumOf { it.setsCompleted }
        val proteinTargetMetDays = logs.foodLogs
            .groupBy { it.dateKey }
            .count { (_, entries) -> entries.sumOf { it.proteinG } >= catalog.profile.dailyProteinGoalG }
        val hydrationGoalMetDays = logs.waterLogs
            .groupBy { it.dateKey }
            .count { (_, entries) -> entries.sumOf { it.amountMl } >= catalog.profile.dailyWaterGoalMl }

        val milestones = listOf(
            MilestoneProgress(
                id = "first_meal",
                title = "Fuel Starter",
                description = "Log your first meal in FitTrack",
                current = totalMealsAllTime.coerceAtMost(1),
                target = 1,
                unit = "meal",
                category = "Nutrition"
            ),
            MilestoneProgress(
                id = "first_workout",
                title = "First Sweat",
                description = "Complete and log your first exercise",
                current = totalWorkoutsAllTime.coerceAtMost(1),
                target = 1,
                unit = "workout",
                category = "Workout"
            ),
            MilestoneProgress(
                id = "hydration_day",
                title = "Hydration Hero",
                description = "Hit your daily water target",
                current = hydrationGoalMetDays.coerceAtMost(1),
                target = 1,
                unit = "day",
                category = "Hydration"
            ),
            MilestoneProgress(
                id = "sets_20",
                title = "Iron Volume",
                description = "Complete 20 total working sets",
                current = totalSetsAllTime,
                target = 20,
                unit = "sets",
                category = "Strength"
            ),
            MilestoneProgress(
                id = "protein_3",
                title = "Protein Pro",
                description = "Hit your protein goal on 3 days",
                current = proteinTargetMetDays,
                target = 3,
                unit = "days",
                category = "Nutrition"
            ),
            MilestoneProgress(
                id = "consistency_streak",
                title = "3-Day Momentum",
                description = "Stay active for 3 consecutive days",
                current = streakDays,
                target = 3,
                unit = "days",
                category = "Consistency"
            ),
            MilestoneProgress(
                id = "workouts_10",
                title = "Double Digits",
                description = "Record 10 total exercise entries",
                current = totalWorkoutsAllTime,
                target = 10,
                unit = "entries",
                category = "Workout"
            )
        )

        return FitTrackUiState(
            isLoaded = true,
            selectedDateKey = dateKey,
            profile = catalog.profile,
            foodCatalog = catalog.foods,
            exerciseCatalog = catalog.exercises,
            todayFoodLogs = todayFoods,
            todayWaterLogs = todayWaters,
            todayWorkoutLogs = todayWorkouts,
            allWorkoutLogs = logs.workoutLogs,
            customMilestones = catalog.customMilestones,
            caloriesConsumed = caloriesConsumed,
            proteinConsumedG = proteinConsumed,
            carbsConsumedG = carbsConsumed,
            fatsConsumedG = fatsConsumed,
            waterConsumedMl = waterConsumedMl,
            caloriesBurned = caloriesBurned,
            totalSetsToday = totalSetsToday,
            totalRepsToday = totalRepsToday,
            workoutMinutesToday = workoutMinutesToday,
            muscleGroupsToday = muscleGroupsToday,
            weeklySummaries = weeklySummaries,
            workoutsThisWeek = activeWorkoutDaysThisWeek,
            workoutStreakDays = streakDays,
            consistencyPercent = consistencyPercent,
            totalWorkoutsAllTime = totalWorkoutsAllTime,
            totalMealsAllTime = totalMealsAllTime,
            totalSetsAllTime = totalSetsAllTime,
            milestones = milestones
        )
    }

    private fun calculateStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        var cursor = DateUtils.todayKey()
        if (!activeDates.contains(cursor)) {
            cursor = DateUtils.offsetDateKey(cursor, -1)
            if (!activeDates.contains(cursor)) return 0
        }
        var streak = 0
        while (activeDates.contains(cursor)) {
            streak++
            cursor = DateUtils.offsetDateKey(cursor, -1)
        }
        return streak
    }

    class Factory(private val repository: FitTrackRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FitTrackViewModel::class.java)) {
                return FitTrackViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
