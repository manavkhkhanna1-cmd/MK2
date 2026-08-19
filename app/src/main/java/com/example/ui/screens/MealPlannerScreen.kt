package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.GroceryItemEntity
import com.example.data.model.RecipeEntity
import com.example.ui.components.DateCalendarStrip
import com.example.ui.components.MacroPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoMintAccent
import com.example.ui.theme.BentoMintContainer
import com.example.ui.theme.BentoMintText
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDark
import com.example.ui.theme.BentoRose
import com.example.ui.theme.BentoRoseAccent
import com.example.ui.theme.BentoRoseBorder
import com.example.ui.theme.BentoRoseContainer
import com.example.ui.theme.BentoRoseText
import com.example.ui.theme.CarbsGreen
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FatGold
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.ProteinBlue
import com.example.ui.theme.SkyTertiary
import com.example.ui.viewmodel.FitPulseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    viewModel: FitPulseViewModel,
    onOpenAddCustomMeal: (String) -> Unit,
    onOpenCreateRecipe: () -> Unit,
    onOpenAddGroceryDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily Planner", "Recipe Library", "Grocery List")

    val selectedRecipe by viewModel.selectedRecipe.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Hero Banner Header
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(120.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, OutlineLight)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_meal_banner),
                    contentDescription = "Nutrition & Meal Prep",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.85f),
                                    Color.Black.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Integrated Meal Planner",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Macro-balanced fuel aligned with your fitness goals",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Navigation
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = BentoPurple,
            modifier = Modifier.clip(RoundedCornerShape(16.dp))
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) BentoPurpleDark else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> DailyPlannerTab(
                viewModel = viewModel,
                onOpenAddCustomMeal = onOpenAddCustomMeal,
                onSelectRecipe = { viewModel.setSelectedRecipe(it) }
            )
            1 -> RecipeLibraryTab(
                viewModel = viewModel,
                onSelectRecipe = { viewModel.setSelectedRecipe(it) },
                onCreateCustomRecipe = onOpenCreateRecipe
            )
            2 -> GroceryListTab(
                viewModel = viewModel,
                onOpenAddGroceryDialog = onOpenAddGroceryDialog
            )
        }
    }

    // Recipe Detail Bottom Sheet
    if (selectedRecipe != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.setSelectedRecipe(null) },
            sheetState = sheetState
        ) {
            RecipeDetailSheetContent(
                recipe = selectedRecipe!!,
                onAddToMealPlan = { mealType ->
                    viewModel.addRecipeToMealPlan(selectedRecipe!!, mealType)
                    viewModel.setSelectedRecipe(null)
                },
                onToggleFavorite = { viewModel.toggleRecipeFavorite(selectedRecipe!!) }
            )
        }
    }
}

@Composable
fun DailyPlannerTab(
    viewModel: FitPulseViewModel,
    onOpenAddCustomMeal: (String) -> Unit,
    onSelectRecipe: (RecipeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val meals by viewModel.currentMealsForDate.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

    val totalCals = meals.sumOf { it.calories }
    val totalProtein = meals.sumOf { it.proteinGrams.toDouble() }.toFloat()
    val totalCarbs = meals.sumOf { it.carbsGrams.toDouble() }.toFloat()
    val totalFat = meals.sumOf { it.fatGrams.toDouble() }.toFloat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Date Selector
        item {
            DateCalendarStrip(
                selectedDate = selectedDate,
                onSelectDate = { viewModel.selectDate(it) },
                onPreviousDay = { viewModel.navigateDateByDays(-1) },
                onNextDay = { viewModel.navigateDateByDays(1) },
                onToday = { viewModel.jumpToToday() }
            )
        }

        // Summary Bento Card for Selected Date
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer),
                border = BorderStroke(1.dp, BentoPurpleBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAY NUTRITION TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = BentoPurpleDark.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Target: ${profile?.dailyCalorieTarget ?: 2000} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoPurpleDark.copy(alpha = 0.8f)
                            )
                        }

                        Text(
                            text = "$totalCals kcal",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = BentoPurpleDark
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MacroPill("Protein", totalProtein, ProteinBlue, Modifier.weight(1f))
                        MacroPill("Carbs", totalCarbs, CarbsGreen, Modifier.weight(1f))
                        MacroPill("Fats", totalFat, FatGold, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.generateSmartMealPlanForDate(selectedDate) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
                            modifier = Modifier.weight(1.2f).testTag("smart_autoplan_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Smart Auto-Plan", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = { viewModel.generateGroceryListFromSelectedMeals() },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BentoPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoPurple),
                            modifier = Modifier.weight(1f).testTag("sync_groceries_btn")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("To Grocery", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Meal Slots
        val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack")
        for (cat in categories) {
            val catMeals = meals.filter { it.mealType.equals(cat, ignoreCase = true) }
            item {
                MealCategoryGroup(
                    categoryName = cat,
                    meals = catMeals,
                    onToggleCompleted = { id, done -> viewModel.toggleMealCompleted(id, done) },
                    onDeleteMeal = { viewModel.deleteMealPlanItem(it) },
                    onAddMeal = { onOpenAddCustomMeal(cat) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun RecipeLibraryTab(
    viewModel: FitPulseViewModel,
    onSelectRecipe: (RecipeEntity) -> Unit,
    onCreateCustomRecipe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recipes by viewModel.allRecipes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.recipeSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedRecipeCategory.collectAsStateWithLifecycle()

    val categories = listOf("All", "High Protein", "Low Carb", "Balanced", "Plant-Based", "Quick 15-Min", "Pre/Post Workout")

    val filteredRecipes = recipes.filter { recipe ->
        val matchesCategory = selectedCategory == "All" || recipe.category.equals(selectedCategory, ignoreCase = true) || recipe.tags.contains(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                recipe.title.contains(searchQuery, ignoreCase = true) ||
                recipe.ingredients.contains(searchQuery, ignoreCase = true) ||
                recipe.tags.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Bar & Create Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setRecipeSearchQuery(it) },
                    placeholder = { Text("Search recipes, ingredients...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setRecipeSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("recipe_search_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onCreateCustomRecipe,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BentoPurple)
                        .testTag("create_recipe_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Recipe",
                        tint = Color.White
                    )
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setRecipeCategory(cat) },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPurple,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Recipe count header
        item {
            Text(
                text = "${filteredRecipes.size} recipes available",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Recipes List
        if (filteredRecipes.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, OutlineLight),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No matching recipes found",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Try adjusting your search terms or create your own custom recipe",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredRecipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onSelectRecipe(recipe) },
                    onToggleFavorite = { viewModel.toggleRecipeFavorite(recipe) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun RecipeCard(
    recipe: RecipeEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BentoMintContainer
                    ) {
                        Text(
                            text = recipe.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = BentoMintText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (recipe.isFavorite) BentoRoseAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Time",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${recipe.prepTimeMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${recipe.calories} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoRoseAccent
                    )
                }

                Text(
                    text = "View Recipe →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BentoPurple
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MacroPill("Protein", recipe.proteinGrams, ProteinBlue)
                MacroPill("Carbs", recipe.carbsGrams, CarbsGreen)
                MacroPill("Fat", recipe.fatGrams, FatGold)
            }
        }
    }
}

@Composable
fun RecipeDetailSheetContent(
    recipe: RecipeEntity,
    onAddToMealPlan: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMealSlot by remember { mutableStateOf("Lunch") }
    val mealSlots = listOf("Breakfast", "Lunch", "Dinner", "Snack")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = BentoMintContainer
            ) {
                Text(
                    text = recipe.category,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoMintText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (recipe.isFavorite) BentoRoseAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Macros & stats card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BentoBlueContainer),
            border = BorderStroke(1.dp, OutlineLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Calories", style = MaterialTheme.typography.labelSmall, color = BentoBlueText.copy(alpha = 0.8f))
                    Text("${recipe.calories} kcal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BentoBlueText)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Protein", style = MaterialTheme.typography.labelSmall, color = BentoBlueText.copy(alpha = 0.8f))
                    Text("${recipe.proteinGrams.toInt()}g", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ProteinBlue)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Carbs", style = MaterialTheme.typography.labelSmall, color = BentoBlueText.copy(alpha = 0.8f))
                    Text("${recipe.carbsGrams.toInt()}g", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CarbsGreen)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Fat", style = MaterialTheme.typography.labelSmall, color = BentoBlueText.copy(alpha = 0.8f))
                    Text("${recipe.fatGrams.toInt()}g", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FatGold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        val ingredientLines = recipe.ingredients.split("\n", "|").filter { it.isNotBlank() }
        for (line in ingredientLines) {
            Row(
                modifier = Modifier.padding(vertical = 2.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("• ", color = BentoPurple, fontWeight = FontWeight.Bold)
                Text(line.trim(), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Preparation & Instructions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        val instructionLines = recipe.instructions.split("\n", "|").filter { it.isNotBlank() }
        for (line in instructionLines) {
            Text(
                text = line.trim(),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick add to meal slot selector
        Text(
            text = "Add to Today's Meal Plan",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mealSlots.forEach { slot ->
                FilterChip(
                    selected = selectedMealSlot == slot,
                    onClick = { selectedMealSlot = slot },
                    label = { Text(slot) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BentoPurple,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onAddToMealPlan(selectedMealSlot) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add to $selectedMealSlot", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun GroceryListTab(
    viewModel: FitPulseViewModel,
    onOpenAddGroceryDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val groceries by viewModel.allGroceryItems.collectAsStateWithLifecycle()

    val categories = listOf("Produce", "Meat & Seafood", "Dairy & Eggs", "Grains & Pantry", "Snacks & Other")
    val checkedCount = groceries.count { it.isChecked }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Smart Grocery Checklist",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$checkedCount of ${groceries.size} items purchased",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (checkedCount > 0) {
                        OutlinedButton(
                            onClick = { viewModel.clearCheckedGroceries() },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, OutlineLight)
                        ) {
                            Text("Clear Done", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Button(
                        onClick = onOpenAddGroceryDialog,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
                        modifier = Modifier.testTag("add_grocery_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Item", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (groceries.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, OutlineLight),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your grocery list is empty",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sync items from your meal plan with one tap or add manual ingredients",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.generateGroceryListFromSelectedMeals() },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync from Meal Plan", color = Color.White)
                        }
                    }
                }
            }
        } else {
            for (category in categories) {
                val categoryItems = groceries.filter { it.category.equals(category, ignoreCase = true) }
                if (categoryItems.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, OutlineLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPurple
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (item in categoryItems) {
                                        GroceryRow(
                                            item = item,
                                            onToggle = { viewModel.toggleGroceryItem(item.id, !item.isChecked) },
                                            onDelete = { viewModel.deleteGroceryItem(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun GroceryRow(
    item: GroceryItemEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggle() }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = BentoPurple)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Medium
            )
            if (item.quantity.isNotBlank() && item.quantity != "1 item") {
                Text(
                    text = item.quantity,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
