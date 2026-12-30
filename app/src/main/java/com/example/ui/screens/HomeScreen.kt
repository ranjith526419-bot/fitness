package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DateNavigatorBar
import com.example.ui.components.FitCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.MetricRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricVolt
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFats
import com.example.ui.theme.MacroProtein
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueDim
import com.example.ui.viewmodel.FitTrackUiState
import com.example.util.DateUtils
import kotlin.math.abs

@Composable
fun HomeScreen(
    state: FitTrackUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onAddWater: (Int) -> Unit,
    onUndoWater: () -> Unit,
    onNavigateNutrition: () -> Unit,
    onNavigateWorkout: () -> Unit,
    onNavigateProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calorieGoal = state.profile.dailyCalorieGoal.coerceAtLeast(1)
    val netCalories = state.caloriesConsumed - state.caloriesBurned
    val remainingCalories = calorieGoal - netCalories
    val calorieProgress = (state.caloriesConsumed.toFloat() / calorieGoal.toFloat()).coerceIn(0f, 1f)
    val waterGoal = state.profile.dailyWaterGoalMl.coerceAtLeast(1)
    val waterProgress by animateFloatAsState(
        targetValue = (state.waterConsumedMl.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "water_progress"
    )
    val unlockedCount = state.milestones.count { it.isUnlocked }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${DateUtils.greetingPrefix()}, ${state.profile.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "FitTrack",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldDim,
                        border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onNavigateProgress)
                            .testTag("home_streak_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Whatshot,
                                contentDescription = "Active streak",
                                tint = ElectricVolt,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.workoutStreakDays}d streak",
                                style = MaterialTheme.typography.labelMedium,
                                color = PulseLime
                            )
                        }
                    }
                }
            }

            // Hero Banner
            item {
                HeroBannerCard(
                    imageRes = R.drawable.img_home_hero,
                    contentDescription = "Dark athletic gym track banner",
                    eyebrow = state.profile.fitnessGoal,
                    title = "Stay consistent.\nOutperform yesterday.",
                    subtitle = "${state.workoutsThisWeek} of ${state.profile.weeklyWorkoutGoal} weekly sessions completed"
                )
            }

            // Date Navigator
            item {
                DateNavigatorBar(
                    selectedDateKey = state.selectedDateKey,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onJumpToday = onJumpToday
                )
            }

            // Daily Activity Overview
            item {
                SectionHeader(
                    title = "Daily Overview",
                    actionLabel = "Analytics",
                    onActionClick = onNavigateProgress,
                    actionTestTag = "home_analytics_action"
                )
                Spacer(modifier = Modifier.height(10.dp))
                FitCard(borderColor = KineticGreen.copy(alpha = 0.3f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        MetricRing(
                            progress = calorieProgress,
                            centerValue = abs(remainingCalories).toString(),
                            centerLabel = if (remainingCalories >= 0) "kcal left" else "kcal over",
                            ringSize = 138.dp,
                            strokeWidth = 12.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OverviewRow(
                                label = "Daily Target",
                                value = "${state.profile.dailyCalorieGoal} kcal",
                                dotColor = TextSecondary
                            )
                            OverviewRow(
                                label = "Food Eaten",
                                value = "${state.caloriesConsumed} kcal",
                                dotColor = PulseLime
                            )
                            OverviewRow(
                                label = "Workout Burn",
                                value = "${state.caloriesBurned} kcal",
                                dotColor = ElectricVolt
                            )
                            OverviewRow(
                                label = "Active Time",
                                value = "${state.workoutMinutesToday} min",
                                dotColor = WaterBlue
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${state.caloriesBurned}",
                            label = "Burned",
                            accent = ElectricVolt,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            icon = Icons.Rounded.FitnessCenter,
                            value = "${state.totalSetsToday}",
                            label = "Sets",
                            accent = KineticGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            icon = Icons.Rounded.WaterDrop,
                            value = "${state.waterConsumedMl}",
                            label = "mL Water",
                            accent = WaterBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Nutrition Summary Card
            item {
                SectionHeader(
                    title = "Nutrition Summary",
                    actionLabel = "Log Food",
                    onActionClick = onNavigateNutrition,
                    actionTestTag = "home_log_food_action"
                )
                Spacer(modifier = Modifier.height(10.dp))
                FitCard(onClick = onNavigateNutrition) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldDim),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restaurant,
                                    contentDescription = "Nutrition summary",
                                    tint = PulseLime,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${state.caloriesConsumed} / ${state.profile.dailyCalorieGoal} kcal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${state.todayFoodLogs.size} meals logged",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open nutrition tracker",
                            tint = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    MacroProgressBar(
                        label = "Protein",
                        currentG = state.proteinConsumedG,
                        goalG = state.profile.dailyProteinGoalG,
                        color = MacroProtein
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MacroProgressBar(
                        label = "Carbohydrates",
                        currentG = state.carbsConsumedG,
                        goalG = state.profile.dailyCarbsGoalG,
                        color = MacroCarbs
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MacroProgressBar(
                        label = "Fats",
                        currentG = state.fatsConsumedG,
                        goalG = state.profile.dailyFatsGoalG,
                        color = MacroFats
                    )
                }
            }

            // Water Intake Tracker
            item {
                SectionHeader(title = "Water Intake")
                Spacer(modifier = Modifier.height(10.dp))
                FitCard(borderColor = WaterBlue.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WaterBlueDim),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = "Hydration",
                                    tint = WaterBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${state.waterConsumedMl} mL",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Goal: ${state.profile.dailyWaterGoalMl} mL (${(waterProgress * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (state.todayWaterLogs.isNotEmpty()) {
                            IconButton(
                                onClick = onUndoWater,
                                modifier = Modifier.testTag("water_undo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = "Undo last water entry",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(SurfaceHighest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(waterProgress)
                                .height(12.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(WaterBlue.copy(alpha = 0.7f), WaterBlue)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onAddWater(250) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WaterBlueDim,
                                contentColor = WaterBlue
                            ),
                            border = BorderStroke(1.dp, WaterBlue.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("water_add_250_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("250 mL", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onAddWater(500) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WaterBlue,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("water_add_500_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("500 mL", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Workout Progress Card
            item {
                SectionHeader(
                    title = "Workout Progress",
                    actionLabel = "Train",
                    onActionClick = onNavigateWorkout,
                    actionTestTag = "home_train_action"
                )
                Spacer(modifier = Modifier.height(10.dp))
                FitCard(onClick = onNavigateWorkout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.todayWorkoutLogs.isEmpty()) {
                                    "Ready for today's session?"
                                } else {
                                    "${state.todayWorkoutLogs.size} exercises completed"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (state.todayWorkoutLogs.isEmpty()) {
                                    "Browse Chest, Back, Shoulders, Arms, Legs & Core exercises."
                                } else {
                                    "${state.totalSetsToday} sets · ${state.totalRepsToday} reps · ${state.caloriesBurned} kcal burned"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = KineticGreen,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = "Start workout",
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    if (state.muscleGroupsToday.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.muscleGroupsToday.take(4).forEach { group ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmeraldDim,
                                    border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = group,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PulseLime,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Progress & Milestones Shortcut Banner
            item {
                FitCard(
                    onClick = onNavigateProgress,
                    borderColor = ElectricVolt.copy(alpha = 0.32f),
                    containerColor = SurfaceElevated,
                    modifier = Modifier.testTag("home_progress_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldDim),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = "Progress & milestones",
                                    tint = ElectricVolt,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Progress & Milestones",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${state.consistencyPercent}% weekly goal · $unlockedCount/${state.milestones.size} milestones",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open progress screen",
                            tint = ElectricVolt
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun OverviewRow(
    label: String,
    value: String,
    dotColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}
