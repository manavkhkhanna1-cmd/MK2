package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.BentoMintContainer
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDark
import com.example.ui.theme.BentoRose
import com.example.ui.theme.BentoRoseContainer
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.FitPulseViewModel

sealed class NavTab(
    val routeIndex: Int,
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    object Dashboard : NavTab(0, "Dashboard", Icons.Filled.Home, Icons.Outlined.Home)
    object MealPlanner : NavTab(1, "Meal Plan", Icons.Filled.Restaurant, Icons.Outlined.Restaurant)
    object Goals : NavTab(2, "Fitness", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter)
    object Analytics : NavTab(3, "Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart)

    companion object {
        val items = listOf(Dashboard, MealPlanner, Goals, Analytics)
    }
}

@Composable
fun MainAppScreen(
    viewModel: FitPulseViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableIntStateOf(0) }

    // Dialog state holders
    var showAddMealDialog by remember { mutableStateOf(false) }
    var addMealCategory by remember { mutableStateOf("Breakfast") }

    var showLogWorkoutDialog by remember { mutableStateOf(false) }
    var showLogWeightDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddGroceryDialog by remember { mutableStateOf(false) }
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BentoPurple,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar")
            ) {
                NavTab.items.forEach { tab ->
                    val isSelected = currentTab == tab.routeIndex
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab.routeIndex },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title,
                                tint = if (isSelected) BentoPurpleDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) BentoPurpleDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = BentoPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.title.lowercase().replace(" ", "_")}")
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentTab == 0 || currentTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (currentTab == 0) {
                            addMealCategory = "Breakfast"
                            showAddMealDialog = true
                        } else {
                            showCreateRecipeDialog = true
                        }
                    },
                    containerColor = BentoPurple,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("main_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_transition"
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToMealPlanner = { currentTab = 1 },
                        onNavigateToWorkouts = { currentTab = 2 },
                        onOpenAddMealDialog = { category ->
                            addMealCategory = category
                            showAddMealDialog = true
                        },
                        onOpenLogWorkoutDialog = { showLogWorkoutDialog = true },
                        onOpenLogWeightDialog = { showLogWeightDialog = true },
                        onOpenAccountDialog = { showAccountDialog = true }
                    )
                    1 -> MealPlannerScreen(
                        viewModel = viewModel,
                        onOpenAddCustomMeal = { category ->
                            addMealCategory = category
                            showAddMealDialog = true
                        },
                        onOpenCreateRecipe = { showCreateRecipeDialog = true },
                        onOpenAddGroceryDialog = { showAddGroceryDialog = true }
                    )
                    2 -> FitnessGoalsScreen(
                        viewModel = viewModel,
                        onOpenEditProfile = { showEditProfileDialog = true },
                        onOpenLogWeightDialog = { showLogWeightDialog = true },
                        onOpenLogWorkoutDialog = { showLogWorkoutDialog = true },
                        onOpenAccountDialog = { showAccountDialog = true }
                    )
                    3 -> AnalyticsScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    // Account & Google Sign-In Dialog
    if (showAccountDialog) {
        com.example.ui.components.AccountAuthDialog(
            currentUser = authUser,
            isLoading = isAuthLoading,
            onSignInWithGoogle = { context ->
                viewModel.signInWithGoogle(context) { success, _ ->
                    if (success) {
                        showAccountDialog = false
                    }
                }
            },
            onSignInWithEmail = { email, password ->
                viewModel.signInWithEmail(email, password) { success, _ ->
                    if (success) {
                        showAccountDialog = false
                    }
                }
            },
            onSignUpWithEmail = { name, email, password ->
                viewModel.signUpWithEmail(name, email, password) { success, _ ->
                    if (success) {
                        showAccountDialog = false
                    }
                }
            },
            onSignInAsGuest = { name, email ->
                viewModel.signInAsGuest(name, email)
                showAccountDialog = false
            },
            onSignOut = {
                viewModel.signOut()
            },
            onDismiss = { showAccountDialog = false }
        )
    }

    // Dialogs
    if (showAddMealDialog) {
        AddMealDialog(
            initialMealType = addMealCategory,
            onDismiss = { showAddMealDialog = false },
            onConfirm = { type, title, portion, cals, p, c, f ->
                viewModel.addMealPlanItem(type, title, portion, cals, p, c, f)
                showAddMealDialog = false
            }
        )
    }

    if (showLogWorkoutDialog) {
        LogWorkoutDialog(
            onDismiss = { showLogWorkoutDialog = false },
            onConfirm = { title, category, duration, calories, intensity, notes ->
                viewModel.logWorkout(title, category, duration, calories, intensity, notes)
                showLogWorkoutDialog = false
            }
        )
    }

    if (showLogWeightDialog) {
        LogWeightDialog(
            currentWeight = profile?.currentWeightKg ?: 70f,
            onDismiss = { showLogWeightDialog = false },
            onConfirm = { weight, bodyFat, notes ->
                viewModel.logWeight(weight, bodyFat, notes)
                showLogWeightDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        EditProfileGoalsDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { name, age, gender, height, currentWt, targetWt, goal, activity, autoCalc, cals, p, c, f, water, workouts ->
                viewModel.saveUserProfile(
                    name = name,
                    age = age,
                    gender = gender,
                    heightCm = height,
                    currentWeightKg = currentWt,
                    targetWeightKg = targetWt,
                    fitnessGoal = goal,
                    activityLevel = activity,
                    autoCalculateMacros = autoCalc,
                    customCalories = cals,
                    customProtein = p,
                    customCarbs = c,
                    customFat = f,
                    customWater = water,
                    weeklyWorkouts = workouts
                )
                showEditProfileDialog = false
            }
        )
    }

    if (showAddGroceryDialog) {
        AddGroceryDialog(
            onDismiss = { showAddGroceryDialog = false },
            onConfirm = { name, category, quantity ->
                viewModel.addCustomGroceryItem(name, category, quantity)
                showAddGroceryDialog = false
            }
        )
    }

    if (showCreateRecipeDialog) {
        CreateRecipeDialog(
            onDismiss = { showCreateRecipeDialog = false },
            onConfirm = { title, category, prepTime, servings, cals, p, c, f, ingredients, instructions, tags ->
                viewModel.createCustomRecipe(
                    title = title,
                    category = category,
                    prepTimeMinutes = prepTime,
                    servings = servings,
                    calories = cals,
                    protein = p,
                    carbs = c,
                    fat = f,
                    ingredients = ingredients,
                    instructions = instructions,
                    tags = tags
                )
                showCreateRecipeDialog = false
            }
        )
    }
}
