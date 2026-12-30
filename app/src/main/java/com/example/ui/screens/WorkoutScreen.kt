package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SeedData
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.WorkoutLogEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricVolt
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.FitTrackUiState
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    state: FitTrackUiState,
    onLogWorkout: (
        exercise: ExerciseEntity,
        sets: Int,
        reps: Int,
        weightKg: Double,
        durationMinutes: Int,
        notes: String
    ) -> Unit,
    onDeleteWorkoutLog: (Long) -> Unit,
    onNavigateProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Library, 1 = History
    var selectedMuscleGroup by rememberSaveable { mutableStateOf("All") }
    var selectedExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    val filteredExercises = remember(state.exerciseCatalog, selectedMuscleGroup) {
        if (selectedMuscleGroup == "All") state.exerciseCatalog
        else state.exerciseCatalog.filter { it.muscleGroup.equals(selectedMuscleGroup, ignoreCase = true) }
    }

    val last7Keys = remember { DateUtils.lastNDaysKeys(7, DateUtils.todayKey()).toSet() }
    val weeklyHistoryGrouped = remember(state.allWorkoutLogs, last7Keys) {
        state.allWorkoutLogs
            .filter { it.dateKey in last7Keys }
            .groupBy { it.dateKey }
            .toList()
            .sortedByDescending { it.first }
    }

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
            item {
                HeroBannerCard(
                    imageRes = R.drawable.img_workout_hero,
                    contentDescription = "Dark gym dumbbells banner",
                    eyebrow = "Workout Tracker",
                    title = "Build strength.\nTrack every set.",
                    subtitle = "${state.totalSetsToday} sets · ${state.caloriesBurned} kcal burned today"
                )
            }

            // Segmented Tab Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TabPill(
                            label = "Exercises",
                            icon = Icons.Rounded.FitnessCenter,
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workout_tab_exercises")
                        )
                        TabPill(
                            label = "Weekly History",
                            icon = Icons.Rounded.History,
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workout_tab_history")
                        )
                    }
                }
            }

            if (activeTab == 0) {
                // Muscle Group Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeedData.muscleGroups.forEach { group ->
                            val isSelected = selectedMuscleGroup == group
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMuscleGroup = group },
                                label = {
                                    Text(group, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = KineticGreen,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = KineticGreen
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("muscle_chip_${group.lowercase()}")
                            )
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = if (selectedMuscleGroup == "All") "All Exercises (${filteredExercises.size})" else "$selectedMuscleGroup (${filteredExercises.size})",
                        actionLabel = "Progress",
                        onActionClick = onNavigateProgress
                    )
                }

                items(filteredExercises, key = { "ex_${it.id}" }) { exercise ->
                    ExerciseCard(
                        exercise = exercise,
                        onClick = { selectedExercise = exercise }
                    )
                }
            } else {
                // Weekly History Summary
                item {
                    FitCard(borderColor = ElectricVolt.copy(alpha = 0.28f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("This Week", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(
                                    text = "${state.workoutsThisWeek} active days · Goal: ${state.profile.weeklyWorkoutGoal} days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldDim,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onNavigateProgress)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = "Open charts",
                                        tint = ElectricVolt,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("Charts", style = MaterialTheme.typography.labelMedium, color = ElectricVolt)
                                }
                            }
                        }
                    }
                }

                if (weeklyHistoryGrouped.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.History,
                            title = "No workouts logged this week",
                            subtitle = "Pick any exercise from Chest, Back, Shoulders, Arms, Legs, or Core to record your first session.",
                            actionLabel = "Browse Exercises",
                            onActionClick = { activeTab = 0 }
                        )
                    }
                } else {
                    weeklyHistoryGrouped.forEach { (dateKey, logs) ->
                        item(key = "header_$dateKey") {
                            val daySets = logs.sumOf { it.setsCompleted }
                            val dayKcal = logs.sumOf { it.caloriesBurned }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = DateUtils.friendlyDateLabel(dateKey),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PulseLime
                                )
                                Text(
                                    text = "$daySets sets · $dayKcal kcal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        items(logs, key = { "wlog_${it.id}" }) { log ->
                            WorkoutHistoryCard(
                                log = log,
                                onDelete = { onDeleteWorkoutLog(log.id) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    // Exercise Instructions & Sets/Reps Logger Bottom Sheet
    selectedExercise?.let { exercise ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var sets by remember(exercise.id) { mutableIntStateOf(exercise.defaultSets) }
        var reps by remember(exercise.id) { mutableIntStateOf(exercise.defaultReps) }
        var weightText by remember(exercise.id) { mutableStateOf("0") }
        var durationText by remember(exercise.id) { mutableStateOf("10") }
        var notes by remember(exercise.id) { mutableStateOf("") }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KineticGreen,
            unfocusedBorderColor = CardBorder,
            focusedContainerColor = SurfaceCard,
            unfocusedContainerColor = SurfaceCard,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = KineticGreen
        )

        ModalBottomSheet(
            onDismissRequest = { selectedExercise = null },
            sheetState = sheetState,
            containerColor = DeepCarbon,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${exercise.muscleGroup} · ${exercise.equipment}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldDim,
                        border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = exercise.difficulty,
                            style = MaterialTheme.typography.labelSmall,
                            color = PulseLime,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Form Instructions Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "INSTRUCTIONS",
                            style = MaterialTheme.typography.labelSmall,
                            color = PulseLime,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = exercise.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Target: ${exercise.targetMuscles}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Sets & Reps Steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepperTile(
                        label = "Sets",
                        value = sets,
                        onDecrement = { if (sets > 1) sets-- },
                        onIncrement = { if (sets < 20) sets++ },
                        minusTag = "sets_minus_button",
                        plusTag = "sets_plus_button",
                        modifier = Modifier.weight(1f)
                    )
                    StepperTile(
                        label = "Reps / Set",
                        value = reps,
                        onDecrement = { if (reps > 1) reps-- },
                        onIncrement = { if (reps < 100) reps++ },
                        minusTag = "reps_minus_button",
                        plusTag = "reps_plus_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Session note (optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                val estimatedBurn = sets * exercise.caloriesPerSet + ((durationText.toIntOrNull() ?: 10) * 2)
                Button(
                    onClick = {
                        onLogWorkout(
                            exercise,
                            sets,
                            reps,
                            weightText.toDoubleOrNull() ?: 0.0,
                            durationText.toIntOrNull() ?: 10,
                            notes
                        )
                        selectedExercise = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KineticGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_log_workout_button")
                ) {
                    Text("Log $sets × $reps (~$estimatedBurn kcal)", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun TabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) KineticGreen else SurfaceCard
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ObsidianBlack else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ObsidianBlack else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: ExerciseEntity,
    onClick: () -> Unit
) {
    val diffColor = when (exercise.difficulty) {
        "Beginner" -> PulseLime
        "Intermediate" -> MacroCarbs
        else -> ElectricVolt
    }
    FitCard(onClick = onClick, contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldDim
                    ) {
                        Text(
                            text = exercise.muscleGroup,
                            style = MaterialTheme.typography.labelSmall,
                            color = PulseLime,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = exercise.difficulty,
                        style = MaterialTheme.typography.labelSmall,
                        color = diffColor
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${exercise.equipment} · ${exercise.defaultSets} sets × ${exercise.defaultReps} reps",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Log ${exercise.name}",
                    tint = PulseLime,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun StepperTile(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    minusTag: String,
    plusTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag(minusTag)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = TextPrimary)
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PulseLime
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag(plusTag)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    log: WorkoutLogEntity,
    onDelete: () -> Unit
) {
    FitCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldDim
                    ) {
                        Text(
                            text = log.muscleGroup,
                            style = MaterialTheme.typography.labelSmall,
                            color = PulseLime,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = DateUtils.formatTime(log.loggedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = log.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                val weightPart = if (log.weightKg > 0.0) " @ ${log.weightKg} kg" else ""
                Text(
                    text = "${log.setsCompleted} sets × ${log.repsPerSet} reps$weightPart · ${log.durationMinutes} min · ${log.caloriesBurned} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (log.notes.isNotBlank()) {
                    Text(
                        text = "\"${log.notes}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete ${log.exerciseName} log",
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
