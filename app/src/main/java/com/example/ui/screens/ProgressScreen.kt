package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CustomMilestoneEntity
import com.example.ui.components.FitCard
import com.example.ui.components.MetricRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.components.WeeklyBarChart
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricVolt
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.viewmodel.FitTrackUiState
import com.example.ui.viewmodel.MilestoneProgress

@Composable
fun ProgressScreen(
    state: FitTrackUiState,
    onBack: () -> Unit,
    onAddCustomMilestone: (title: String, targetLabel: String, category: String) -> Unit,
    onToggleCustomMilestone: (CustomMilestoneEntity) -> Unit,
    onDeleteCustomMilestone: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var chartMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Sets, 1 = Calories, 2 = Water
    var showAddMilestoneDialog by remember { mutableStateOf(false) }

    val labels = remember(state.weeklySummaries) { state.weeklySummaries.map { it.dayLabel } }
    val chartValues = remember(state.weeklySummaries, chartMode) {
        when (chartMode) {
            0 -> state.weeklySummaries.map { it.workoutSets.toFloat() }
            1 -> state.weeklySummaries.map { it.caloriesConsumed.toFloat() }
            else -> state.weeklySummaries.map { it.waterMl.toFloat() }
        }
    }
    val chartGoal = when (chartMode) {
        0 -> 12f
        1 -> state.profile.dailyCalorieGoal.toFloat()
        else -> state.profile.dailyWaterGoalMl.toFloat()
    }
    val chartColor = when (chartMode) {
        0 -> KineticGreen
        1 -> MacroCarbs
        else -> WaterBlue
    }
    val chartTitle = when (chartMode) {
        0 -> "Workout Sets (Last 7 Days)"
        1 -> "Calories Logged (Last 7 Days)"
        else -> "Water Intake mL (Last 7 Days)"
    }
    val emptyHint = when (chartMode) {
        0 -> "Log workouts to build your volume chart"
        1 -> "Log meals to visualize calorie intake"
        else -> "Tap +250 mL on Home to track hydration"
    }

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
            // Top App Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("progress_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Progress & Milestones",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Consistency, trends & achievements",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Consistency Ring Card
            item {
                FitCard(borderColor = KineticGreen.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        MetricRing(
                            progress = state.consistencyPercent / 100f,
                            centerValue = "${state.consistencyPercent}%",
                            centerLabel = "weekly goal",
                            ringSize = 132.dp,
                            strokeWidth = 12.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Workout Consistency",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.workoutsThisWeek} of ${state.profile.weeklyWorkoutGoal} active training days this week.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldDim,
                                border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Whatshot,
                                        contentDescription = "Streak",
                                        tint = ElectricVolt,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${state.workoutStreakDays}-day streak",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PulseLime
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniTile(
                            icon = Icons.Rounded.FitnessCenter,
                            value = "${state.totalSetsAllTime}",
                            label = "Total Sets",
                            accent = KineticGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${state.totalWorkoutsAllTime}",
                            label = "Logged",
                            accent = ElectricVolt,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniTile(
                            icon = Icons.Rounded.EmojiEvents,
                            value = "$unlockedCount/${state.milestones.size}",
                            label = "Unlocked",
                            accent = MacroCarbs,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Weekly Activity Chart
            item {
                SectionHeader(title = "Weekly Activity")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(0, "Sets", Icons.Rounded.FitnessCenter),
                        Triple(1, "Calories", Icons.Rounded.LocalFireDepartment),
                        Triple(2, "Water", Icons.Rounded.WaterDrop)
                    ).forEach { (idx, label, _) ->
                        FilterChip(
                            selected = chartMode == idx,
                            onClick = { chartMode = idx },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KineticGreen,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = chartMode == idx,
                                borderColor = CardBorder,
                                selectedBorderColor = KineticGreen
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FitCard {
                    Text(
                        text = chartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dashed line marks your daily target",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    WeeklyBarChart(
                        labels = labels,
                        values = chartValues,
                        goalValue = chartGoal,
                        barColor = chartColor,
                        emptyHint = emptyHint
                    )
                }
            }

            // Auto-tracked Milestones
            item {
                SectionHeader(title = "Personal Milestones ($unlockedCount/${state.milestones.size})")
            }

            items(state.milestones, key = { it.id }) { milestone ->
                MilestoneCard(milestone = milestone)
            }

            // User Custom Goals / Milestones
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = "Custom Goals",
                    actionLabel = "+ Add Goal",
                    onActionClick = { showAddMilestoneDialog = true },
                    actionTestTag = "add_custom_milestone_button"
                )
            }

            if (state.customMilestones.isEmpty()) {
                item {
                    FitCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Set your own fitness target",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "e.g., Run 5 km under 28 min or hit 20 push-ups.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { showAddMilestoneDialog = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add custom goal", tint = PulseLime)
                            }
                        }
                    }
                }
            } else {
                items(state.customMilestones, key = { "cm_${it.id}" }) { custom ->
                    CustomMilestoneCard(
                        milestone = custom,
                        onToggle = { onToggleCustomMilestone(custom) },
                        onDelete = { onDeleteCustomMilestone(custom.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddMilestoneDialog) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KineticGreen,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = KineticGreen
        )

        AlertDialog(
            onDismissRequest = { showAddMilestoneDialog = false },
            containerColor = DeepCarbon,
            title = { Text("New Personal Milestone", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Goal Title (e.g., 5K Run)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("Target (e.g., Under 28 min)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMilestoneDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddCustomMilestone(title, target, "Personal")
                            showAddMilestoneDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KineticGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Save Goal")
                }
            }
        )
    }
}

@Composable
private fun MilestoneCard(milestone: MilestoneProgress) {
    val animatedProgress by animateFloatAsState(
        targetValue = milestone.fraction,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "milestone_${milestone.id}"
    )

    FitCard(
        borderColor = if (milestone.isUnlocked) KineticGreen.copy(alpha = 0.55f) else CardBorder,
        contentPadding = 15.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (milestone.isUnlocked) KineticGreen else SurfaceHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = milestone.title,
                    tint = if (milestone.isUnlocked) ObsidianBlack else TextTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (milestone.isUnlocked) PulseLime else TextPrimary
                    )
                    Text(
                        text = "${milestone.current.coerceAtMost(milestone.target)} / ${milestone.target} ${milestone.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (milestone.isUnlocked) PulseLime else TextSecondary
                    )
                }
                Text(
                    text = milestone.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (milestone.isUnlocked) ElectricVolt else KineticGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomMilestoneCard(
    milestone: CustomMilestoneEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    FitCard(
        onClick = onToggle,
        borderColor = if (milestone.isCompleted) KineticGreen.copy(alpha = 0.5f) else CardBorder,
        contentPadding = 14.dp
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
                Icon(
                    imageVector = if (milestone.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (milestone.isCompleted) "Completed" else "Incomplete",
                    tint = if (milestone.isCompleted) PulseLime else TextTertiary,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (milestone.isCompleted) TextSecondary else TextPrimary,
                        textDecoration = if (milestone.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = milestone.targetLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete milestone",
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
