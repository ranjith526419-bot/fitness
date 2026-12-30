package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SeedData
import com.example.data.local.entity.UserProfileEntity
import com.example.ui.components.FitCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniTile
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricVolt
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaterBlue
import com.example.ui.viewmodel.FitTrackUiState
import com.example.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: FitTrackUiState,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onToggleInterest: (String) -> Unit,
    onNavigateProgress: () -> Unit,
    onClearSelectedDayLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val profile = state.profile
    val selectedInterests = remember(profile.interestsCsv) {
        profile.interestsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_profile_avatar) else null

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
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }

            // Hero Identity Card
            item {
                FitCard(borderColor = KineticGreen.copy(alpha = 0.35f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .border(2.dp, KineticGreen, CircleShape)
                                .background(SurfaceElevated)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_profile_avatar,
                                contentDescription = "User profile avatar",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Age ${profile.age} · ${profile.activityLevel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldDim,
                            border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = profile.fitnessGoal,
                                style = MaterialTheme.typography.labelMedium,
                                color = PulseLime,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = PulseLime, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile & Targets", color = PulseLime)
                        }
                    }
                }
            }

            // Lifetime Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniTile(
                        icon = Icons.Rounded.Restaurant,
                        value = "${state.totalMealsAllTime}",
                        label = "Meals Logged",
                        accent = PulseLime,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        icon = Icons.Rounded.FitnessCenter,
                        value = "${state.totalSetsAllTime}",
                        label = "Total Sets",
                        accent = ElectricVolt,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        icon = Icons.Rounded.EmojiEvents,
                        value = "${state.milestones.count { it.isUnlocked }}",
                        label = "Milestones",
                        accent = WaterBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Progress Shortcut
            item {
                FitCard(
                    onClick = onNavigateProgress,
                    borderColor = ElectricVolt.copy(alpha = 0.3f)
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
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldDim),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = "Progress", tint = ElectricVolt)
                            }
                            Column {
                                Text("Progress & Milestones", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("Weekly charts & custom goals", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open progress", tint = ElectricVolt)
                    }
                }
            }

            // Fitness Interests
            item {
                SectionHeader(title = "Fitness Interests")
                Spacer(modifier = Modifier.height(8.dp))
                FitCard {
                    Text(
                        text = "Tap to customize your focus areas",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeedData.allInterests.forEach { interest ->
                            val isSelected = interest in selectedInterests
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleInterest(interest) },
                                label = { Text(interest, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = KineticGreen,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = SurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = KineticGreen
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }

            // Activity Preferences
            item {
                SectionHeader(title = "Activity Preferences")
                Spacer(modifier = Modifier.height(8.dp))
                FitCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Activity Level", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SeedData.activityLevels.forEach { level ->
                                    val isSelected = profile.activityLevel == level
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSaveProfile(profile.copy(activityLevel = level)) },
                                        label = { Text(level, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = KineticGreen,
                                            selectedLabelColor = ObsidianBlack,
                                            containerColor = SurfaceElevated,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = CardBorder,
                                            selectedBorderColor = KineticGreen
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = PulseLime, modifier = Modifier.size(16.dp))
                                Text("Preferred Workout Time", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SeedData.preferredTimes.forEach { time ->
                                    val isSelected = profile.preferredWorkoutTime == time
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) KineticGreen else SurfaceElevated,
                                        border = BorderStroke(1.dp, if (isSelected) KineticGreen else CardBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSaveProfile(profile.copy(preferredWorkoutTime = time)) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = time,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) ObsidianBlack else TextSecondary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Targets Summary
            item {
                SectionHeader(title = "Daily Targets")
                Spacer(modifier = Modifier.height(8.dp))
                FitCard {
                    TargetRow("Calories", "${profile.dailyCalorieGoal} kcal")
                    TargetRow("Protein", "${profile.dailyProteinGoalG} g")
                    TargetRow("Carbohydrates", "${profile.dailyCarbsGoalG} g")
                    TargetRow("Fats", "${profile.dailyFatsGoalG} g")
                    TargetRow("Water Intake", "${profile.dailyWaterGoalMl} mL")
                    TargetRow("Weekly Workouts", "${profile.weeklyWorkoutGoal} days / week")
                }
            }

            // Data Management
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ErrorContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showClearConfirm = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear daily logs",
                            tint = ErrorRed
                        )
                        Column {
                            Text(
                                text = "Clear ${DateUtils.friendlyDateLabel(state.selectedDateKey)}'s Logs",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Removes food, water & workout entries for that day",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showEditDialog = false
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = DeepCarbon,
            title = { Text("Clear Daily Logs?", color = TextPrimary) },
            text = {
                Text(
                    "This will permanently delete all meal, water, and workout logs saved for ${DateUtils.friendlyDateLabel(state.selectedDateKey)}.",
                    color = TextSecondary
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearSelectedDayLogs()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextPrimary)
                ) {
                    Text("Clear Logs")
                }
            }
        )
    }
}

@Composable
private fun TargetRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    profile: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }
    var goal by remember { mutableStateOf(profile.fitnessGoal) }
    var calText by remember { mutableStateOf(profile.dailyCalorieGoal.toString()) }
    var proteinText by remember { mutableStateOf(profile.dailyProteinGoalG.toString()) }
    var carbsText by remember { mutableStateOf(profile.dailyCarbsGoalG.toString()) }
    var fatsText by remember { mutableStateOf(profile.dailyFatsGoalG.toString()) }
    var waterText by remember { mutableStateOf(profile.dailyWaterGoalMl.toString()) }
    var weeklyGoalText by remember { mutableStateOf(profile.weeklyWorkoutGoal.toString()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = KineticGreen,
        unfocusedBorderColor = CardBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = KineticGreen
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepCarbon,
        title = { Text("Edit Profile & Targets", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weeklyGoalText,
                        onValueChange = { weeklyGoalText = it.filter { c -> c.isDigit() } },
                        label = { Text("Workouts/wk") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Primary Goal", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SeedData.fitnessGoals.forEach { g ->
                        val selected = goal == g
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) KineticGreen else SurfaceCard,
                            border = BorderStroke(1.dp, if (selected) KineticGreen else CardBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { goal = g }
                        ) {
                            Text(
                                text = g,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ObsidianBlack else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter { c -> c.isDigit() } },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waterText,
                        onValueChange = { waterText = it.filter { c -> c.isDigit() } },
                        label = { Text("Water mL") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it.filter { c -> c.isDigit() } },
                        label = { Text("Prot g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Carbs g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatsText,
                        onValueChange = { fatsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Fats g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.ifBlank { profile.name },
                            age = ageText.toIntOrNull() ?: profile.age,
                            fitnessGoal = goal,
                            dailyCalorieGoal = calText.toIntOrNull() ?: profile.dailyCalorieGoal,
                            dailyProteinGoalG = proteinText.toIntOrNull() ?: profile.dailyProteinGoalG,
                            dailyCarbsGoalG = carbsText.toIntOrNull() ?: profile.dailyCarbsGoalG,
                            dailyFatsGoalG = fatsText.toIntOrNull() ?: profile.dailyFatsGoalG,
                            dailyWaterGoalMl = waterText.toIntOrNull() ?: profile.dailyWaterGoalMl,
                            weeklyWorkoutGoal = weeklyGoalText.toIntOrNull() ?: profile.weeklyWorkoutGoal
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KineticGreen,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("Save")
            }
        }
    )
}
