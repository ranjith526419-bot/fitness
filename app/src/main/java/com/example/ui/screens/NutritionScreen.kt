package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.local.entity.FoodItemEntity
import com.example.data.local.entity.FoodLogEntity
import com.example.ui.components.DateNavigatorBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFats
import com.example.ui.theme.MacroProtein
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.FitTrackUiState
import com.example.util.DateUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    state: FitTrackUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onLogFood: (FoodItemEntity, String, Double) -> Unit,
    onAddCustomFood: (
        name: String,
        category: String,
        servingLabel: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatsG: Double,
        logImmediately: Boolean,
        mealType: String
    ) -> Unit,
    onDeleteFoodLog: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedMealFilter by rememberSaveable { mutableStateOf("All") }
    var selectedFoodForSheet by remember { mutableStateOf<FoodItemEntity?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }

    val filteredFoods = remember(state.foodCatalog, searchQuery) {
        if (searchQuery.isBlank()) {
            state.foodCatalog
        } else {
            val q = searchQuery.trim().lowercase()
            state.foodCatalog.filter {
                it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
        }
    }

    val filteredLogs = remember(state.todayFoodLogs, selectedMealFilter) {
        if (selectedMealFilter == "All") state.todayFoodLogs
        else state.todayFoodLogs.filter { it.mealType.equals(selectedMealFilter, ignoreCase = true) }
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
                    imageRes = R.drawable.img_nutrition_hero,
                    contentDescription = "Healthy athlete meal bowl banner",
                    eyebrow = "Nutrition Tracker",
                    title = "Fuel every rep\nwith precision.",
                    subtitle = "${state.caloriesConsumed} of ${state.profile.dailyCalorieGoal} kcal logged"
                )
            }

            item {
                DateNavigatorBar(
                    selectedDateKey = state.selectedDateKey,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onJumpToday = onJumpToday
                )
            }

            // Macro Summary Card
            item {
                FitCard(borderColor = KineticGreen.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Macros",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.caloriesConsumed} kcal eaten · ${(state.profile.dailyCalorieGoal - state.caloriesConsumed).coerceAtLeast(0)} left",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = { showCustomFoodDialog = true },
                            border = BorderStroke(1.dp, KineticGreen.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("custom_food_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = PulseLime,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom", color = PulseLime, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    MacroProgressBar("Protein", state.proteinConsumedG, state.profile.dailyProteinGoalG, MacroProtein)
                    Spacer(modifier = Modifier.height(10.dp))
                    MacroProgressBar("Carbs", state.carbsConsumedG, state.profile.dailyCarbsGoalG, MacroCarbs)
                    Spacer(modifier = Modifier.height(10.dp))
                    MacroProgressBar("Fats", state.fatsConsumedG, state.profile.dailyFatsGoalG, MacroFats)
                }
            }

            // Searchable Food Database
            item {
                SectionHeader(title = "Food Database")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search chicken, oats, salmon, rice...",
                            color = TextTertiary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Search foods", tint = PulseLime)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KineticGreen,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = KineticGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("food_search_input")
                )
            }

            // Food catalog quick results
            val displayedFoods = if (searchQuery.isBlank()) filteredFoods.take(6) else filteredFoods.take(12)
            if (displayedFoods.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "No foods matched \"$searchQuery\"",
                        subtitle = "Add it as a custom food to save it in your local database.",
                        actionLabel = "Add Custom Food",
                        onActionClick = { showCustomFoodDialog = true }
                    )
                }
            } else {
                items(displayedFoods, key = { "catalog_${it.id}" }) { food ->
                    FoodCatalogRow(
                        food = food,
                        onSelect = { selectedFoodForSheet = food }
                    )
                }
                if (searchQuery.isBlank() && state.foodCatalog.size > 6) {
                    item {
                        Text(
                            text = "Showing 6 of ${state.foodCatalog.size} foods — search above to browse all.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            // Daily Food Logs
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = "${DateUtils.friendlyDateLabel(state.selectedDateKey)}'s Food Log"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All") + SeedData.mealTypes).forEach { meal ->
                        FilterChip(
                            selected = selectedMealFilter == meal,
                            onClick = { selectedMealFilter = meal },
                            label = {
                                Text(meal, style = MaterialTheme.typography.labelMedium)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KineticGreen,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedMealFilter == meal,
                                borderColor = CardBorder,
                                selectedBorderColor = KineticGreen
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Restaurant,
                        title = "No meals logged yet",
                        subtitle = "Tap any item in the food database above or add a custom food to start tracking."
                    )
                }
            } else {
                items(filteredLogs, key = { "log_${it.id}" }) { log ->
                    FoodLogCard(
                        log = log,
                        onDelete = { onDeleteFoodLog(log.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    // Bottom sheet to configure meal type & serving size
    selectedFoodForSheet?.let { food ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var mealType by remember(food.id) { mutableStateOf(SeedData.mealTypes.first()) }
        var multiplier by remember(food.id) { mutableDoubleStateOf(1.0) }

        ModalBottomSheet(
            onDismissRequest = { selectedFoodForSheet = null },
            sheetState = sheetState,
            containerColor = DeepCarbon,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${food.category} · Base serving: ${food.servingLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldDim
                    ) {
                        Text(
                            text = "${(food.calories * multiplier).roundToInt()} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            color = PulseLime,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Calculated macros preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MacroPreviewChip("Protein", "${((food.proteinG * multiplier * 10).roundToInt() / 10.0)}g", MacroProtein, Modifier.weight(1f))
                    MacroPreviewChip("Carbs", "${((food.carbsG * multiplier * 10).roundToInt() / 10.0)}g", MacroCarbs, Modifier.weight(1f))
                    MacroPreviewChip("Fats", "${((food.fatsG * multiplier * 10).roundToInt() / 10.0)}g", MacroFats, Modifier.weight(1f))
                }

                // Serving multiplier stepper
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Servings", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (multiplier > 0.5) multiplier -= 0.5 },
                                modifier = Modifier.testTag("serving_minus_button")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease servings", tint = TextPrimary)
                            }
                            Text(
                                text = String.format("%.1fx", multiplier),
                                style = MaterialTheme.typography.titleLarge,
                                color = PulseLime,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            IconButton(
                                onClick = { if (multiplier < 10.0) multiplier += 0.5 },
                                modifier = Modifier.testTag("serving_plus_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase servings", tint = TextPrimary)
                            }
                        }
                    }
                }

                // Meal type selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Meal Type", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeedData.mealTypes.forEach { type ->
                            val isSelected = mealType == type
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) KineticGreen else SurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) KineticGreen else CardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { mealType = type }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = type,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) ObsidianBlack else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onLogFood(food, mealType, multiplier)
                        selectedFoodForSheet = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KineticGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_log_food_button")
                ) {
                    Text("Add to $mealType Log", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    if (showCustomFoodDialog) {
        CustomFoodDialog(
            onDismiss = { showCustomFoodDialog = false },
            onSave = { name, category, serving, cal, pro, carb, fat, logNow, mealType ->
                onAddCustomFood(name, category, serving, cal, pro, carb, fat, logNow, mealType)
                showCustomFoodDialog = false
            }
        )
    }
}

@Composable
private fun FoodCatalogRow(
    food: FoodItemEntity,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (food.isCustom) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmeraldDim
                        ) {
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelSmall,
                                color = PulseLime,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${food.servingLabel} · P ${food.proteinG.toInt()}g · C ${food.carbsG.toInt()}g · F ${food.fatsG.toInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${food.calories} kcal",
                    style = MaterialTheme.typography.labelLarge,
                    color = PulseLime
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(EmeraldDim),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Log ${food.name}",
                        tint = PulseLime,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodLogCard(
    log: FoodLogEntity,
    onDelete: () -> Unit
) {
    FitCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceElevated
                    ) {
                        Text(
                            text = log.mealType,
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
                    text = log.foodName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${String.format("%.1fx", log.servingMultiplier)} ${log.servingLabel} · P ${log.proteinG.toInt()}g · C ${log.carbsG.toInt()}g · F ${log.fatsG.toInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${log.calories} kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${log.foodName}",
                        tint = TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroPreviewChip(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun CustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Double, Double, Double, Boolean, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("1 serving") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatsText by remember { mutableStateOf("") }
    var logImmediately by remember { mutableStateOf(true) }
    var mealType by remember { mutableStateOf(SeedData.mealTypes.first()) }
    var validationError by remember { mutableStateOf<String?>(null) }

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
        title = { Text("Add Custom Food", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text("Food Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = { Text("Serving Size (e.g. 1 bowl, 100g)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatsText,
                        onValueChange = { fatsText = it },
                        label = { Text("Fats g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Log for today immediately", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = logImmediately,
                        onCheckedChange = { logImmediately = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = KineticGreen
                        )
                    )
                }
                AnimatedVisibility(visible = validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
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
                    val cal = caloriesText.toIntOrNull()
                    if (name.isBlank() || cal == null) {
                        validationError = "Please enter a food name and calories."
                    } else {
                        onSave(
                            name.trim(),
                            "Custom",
                            serving.ifBlank { "1 serving" },
                            cal,
                            proteinText.toDoubleOrNull() ?: 0.0,
                            carbsText.toDoubleOrNull() ?: 0.0,
                            fatsText.toDoubleOrNull() ?: 0.0,
                            logImmediately,
                            mealType
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KineticGreen,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("Save Food")
            }
        }
    )
}
