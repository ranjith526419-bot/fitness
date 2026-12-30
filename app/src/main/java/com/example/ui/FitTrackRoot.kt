package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.KineticGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PulseLime
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.FitTrackViewModel

private data class NavTabItem(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavTabItem(AppDestination.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppDestination.NUTRITION, "Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_nutrition"),
    NavTabItem(AppDestination.WORKOUT, "Workout", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workout"),
    NavTabItem(AppDestination.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

private enum class ScreenKey {
    HOME, NUTRITION, WORKOUT, PROFILE, PROGRESS
}

@Composable
fun FitTrackRoot(viewModel: FitTrackViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var showProgress by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val screenKey = if (showProgress) {
        ScreenKey.PROGRESS
    } else {
        when (currentTab) {
            AppDestination.HOME -> ScreenKey.HOME
            AppDestination.NUTRITION -> ScreenKey.NUTRITION
            AppDestination.WORKOUT -> ScreenKey.WORKOUT
            AppDestination.PROFILE -> ScreenKey.PROFILE
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianBlack,
                        DeepCarbon,
                        ObsidianBlack
                    )
                )
            )
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary,
                        actionColor = PulseLime
                    )
                }
            },
            bottomBar = {
                if (!useRail && !showProgress) {
                    Box {
                        HorizontalDivider(color = CardBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = DeepCarbon,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val isSelected = currentTab == item.destination
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        showProgress = false
                                        currentTab = item.destination
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PulseLime,
                                        selectedTextColor = PulseLime,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = EmeraldDim
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !showProgress) {
                    NavigationRail(
                        containerColor = DeepCarbon,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        navItems.forEach { item ->
                            val isSelected = currentTab == item.destination
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    showProgress = false
                                    currentTab = item.destination
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PulseLime,
                                    selectedTextColor = PulseLime,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = EmeraldDim
                                ),
                                modifier = Modifier.testTag("${item.testTag}_rail")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalDivider(color = CardBorder, modifier = Modifier.fillMaxHeight().width(1.dp))
                }

                AnimatedContent(
                    targetState = screenKey,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    modifier = Modifier.weight(1f),
                    label = "fittrack_screen_transition"
                ) { target ->
                    when (target) {
                        ScreenKey.HOME -> HomeScreen(
                            state = state,
                            onPreviousDay = viewModel::selectPreviousDay,
                            onNextDay = viewModel::selectNextDay,
                            onJumpToday = viewModel::selectToday,
                            onAddWater = viewModel::addWater,
                            onUndoWater = viewModel::undoLastWater,
                            onNavigateNutrition = { currentTab = AppDestination.NUTRITION },
                            onNavigateWorkout = { currentTab = AppDestination.WORKOUT },
                            onNavigateProgress = { showProgress = true }
                        )

                        ScreenKey.NUTRITION -> NutritionScreen(
                            state = state,
                            onPreviousDay = viewModel::selectPreviousDay,
                            onNextDay = viewModel::selectNextDay,
                            onJumpToday = viewModel::selectToday,
                            onLogFood = viewModel::logFood,
                            onAddCustomFood = viewModel::addCustomFoodAndOptionallyLog,
                            onDeleteFoodLog = viewModel::deleteFoodLog
                        )

                        ScreenKey.WORKOUT -> WorkoutScreen(
                            state = state,
                            onLogWorkout = viewModel::logWorkout,
                            onDeleteWorkoutLog = viewModel::deleteWorkoutLog,
                            onNavigateProgress = { showProgress = true }
                        )

                        ScreenKey.PROFILE -> ProfileScreen(
                            state = state,
                            onSaveProfile = viewModel::updateProfile,
                            onToggleInterest = viewModel::toggleInterest,
                            onNavigateProgress = { showProgress = true },
                            onClearSelectedDayLogs = viewModel::clearSelectedDateLogs
                        )

                        ScreenKey.PROGRESS -> ProgressScreen(
                            state = state,
                            onBack = { showProgress = false },
                            onAddCustomMilestone = viewModel::addCustomMilestone,
                            onToggleCustomMilestone = viewModel::toggleCustomMilestone,
                            onDeleteCustomMilestone = viewModel::deleteCustomMilestone
                        )
                    }
                }
            }
        }
    }
}
