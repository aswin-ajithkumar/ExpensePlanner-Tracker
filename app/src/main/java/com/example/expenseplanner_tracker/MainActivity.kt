package com.example.expenseplanner_tracker

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.expenseplanner_tracker.model.ExpenseCategory
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.model.displayNameRes
import com.example.expenseplanner_tracker.ui.ExpenseViewModel
import com.example.expenseplanner_tracker.ui.screens.DashboardScreen
import com.example.expenseplanner_tracker.ui.screens.ExpenseScreen
import com.example.expenseplanner_tracker.ui.screens.IncomeScreen
import com.example.expenseplanner_tracker.ui.screens.SavingsScreen
import com.example.expenseplanner_tracker.ui.screens.SplashScreenView
import com.example.expenseplanner_tracker.util.LocalActivity
import com.example.expenseplanner_tracker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val viewModel = ViewModelProvider(this)[ExpenseViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            val themeMode = viewModel.themeMode.value
            val languageCode = viewModel.languageCode.value
            
            val context = LocalContext.current
            val localizedContext = remember(languageCode) {
                com.example.expenseplanner_tracker.util.LocaleHelper.wrap(context, languageCode)
            }
            
            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalActivity provides this@MainActivity,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity
            ) {
                val isDarkTheme = when (themeMode) {
                    "LIGHT" -> false
                    "DARK" -> true
                    else -> isSystemInDarkTheme()
                }
                ExpensePlannerTrackerTheme(darkTheme = isDarkTheme) {
                    var showSplashScreen by remember { mutableStateOf(true) }
                    if (showSplashScreen) {
                        SplashScreenView(onSplashFinished = { showSplashScreen = false })
                    } else {
                        MainAppScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun MainAppScreen(viewModel: ExpenseViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showQuickAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            CustomBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onQuickAddClick = { showQuickAddDialog = true }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val screenModifier = Modifier.padding(
            top = innerPadding.calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding() + 4.dp // Add safety offset
        )
        
        when (selectedTab) {
            0 -> DashboardScreen(
                viewModel = viewModel, 
                modifier = screenModifier,
                onQuickAddClick = { showQuickAddDialog = true }
            )
            1 -> ExpenseScreen(viewModel = viewModel, modifier = screenModifier)
            2 -> SavingsScreen(viewModel = viewModel, modifier = screenModifier)
            3 -> IncomeScreen(viewModel = viewModel, modifier = screenModifier)
        }
    }

   /* if (showQuickAddDialog) {
        QuickAddTransactionDialog(
            viewModel = viewModel,
            onDismiss = { showQuickAddDialog = false }
        )
    }*/
}

@Composable
fun CustomBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onQuickAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .height(80.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bottom Bar main capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home / Dashboard Tab
            BottomTabItem(
                selected = selectedTab == 0,
                icon = { tint -> Icon(Icons.Default.Home, contentDescription = stringResource(R.string.dashboard), tint = tint, modifier = Modifier.size(24.dp)) },
                onClick = { onTabSelected(0) },
                modifier = Modifier.weight(1f)
            )

            // Analytics / Expense breakdown Tab
            BottomTabItem(
                selected = selectedTab == 1,
                icon = { tint -> AnalyticsIcon(tint = tint) },
                onClick = { onTabSelected(1) },
                modifier = Modifier.weight(1f)
            )

            // Transparent spacer for the floating center plus button
//            Spacer(modifier = Modifier.weight(1f))

            // Wallet / Savings Tab
            BottomTabItem(
                selected = selectedTab == 2,
                icon = { tint -> WalletIcon(tint = tint) },
                onClick = { onTabSelected(2) },
                modifier = Modifier.weight(1f)
            )

            // Profile / Income Streams Tab
            BottomTabItem(
                selected = selectedTab == 3,
                icon = { tint -> ProfileIcon(tint = tint) },
                onClick = { onTabSelected(3) },
                modifier = Modifier.weight(1f)
            )
        }

        // Floating action button in the center
        /*Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-8).dp)
                .size(56.dp)
                .background(
                    color = PremiumPrimary,
                    shape = CircleShape
                )
                .clickable { onQuickAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Quick Add",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }*/
    }
}

@Composable
fun BottomTabItem(
    selected: Boolean,
    icon: @Composable (Color) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val tint = if (selected) PremiumPrimary else PremiumUnselectedTab
        icon(tint)
        if (selected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(PremiumPrimary)
            )
        }
    }
}

// Canvas icons for custom aesthetic
@Composable
fun AnalyticsIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 240f,
            useCenter = true
        )
        drawArc(
            color = tint.copy(alpha = 0.6f),
            startAngle = 240f,
            sweepAngle = 120f,
            useCenter = true,
            topLeft = Offset(1.5.dp.toPx(), -1.5.dp.toPx())
        )
    }
}

@Composable
fun WalletIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val strokeWidth = 2.dp.toPx()
        val rectSize = Size(size.width, size.height * 0.7f)
        val rectTopLeft = Offset(0f, size.height * 0.15f)
        drawRoundRect(
            color = tint,
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.65f, size.height * 0.35f),
            size = Size(size.width * 0.35f, size.height * 0.3f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

@Composable
fun ProfileIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color = tint,
            radius = 4.5.dp.toPx(),
            center = Offset(size.width / 2, size.height * 0.3f),
            style = Stroke(width = strokeWidth)
        )
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.15f, size.height * 0.55f),
            size = Size(size.width * 0.7f, size.height * 0.45f),
            style = Stroke(width = strokeWidth)
        )
    }
}

/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTransactionDialog(
    viewModel: ExpenseViewModel,
    onDismiss: () -> Unit
) {
    var dialogTab by remember { mutableIntStateOf(0) } // 0: Expense, 1: Income, 2: Savings
    
    // Form fields
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    
    // Expense unique fields
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.LIVING_EXPENSES) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    
    // Income unique fields
    var incomeSource by remember { mutableStateOf("") }
    
    // Savings unique fields
    var savingsGoal by remember { mutableStateOf("") }
    
    // Shared Date
    val activity = LocalActivity.current
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    val datePickerDialog = remember {
        DatePickerDialog(
            activity,
            { _, year, month, dayOfMonth ->
                selectedDate = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        )
    }
    
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.quick_add), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(12.dp))
                // Tab Selection Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    val tabs = listOf(
                        stringResource(R.string.expense),
                        stringResource(R.string.income),
                        stringResource(R.string.saving)
                    )
                    tabs.forEachIndexed { index, label ->
                        val active = dialogTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) PremiumPrimary else Color.Transparent)
                                .clickable { dialogTab = index }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) Color.White else PremiumUnselectedTab
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.title_placeholder_expense)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text(stringResource(R.string.amount_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Render dynamic inputs based on selected tab
                when (dialogTab) {
                    0 -> {
                        // Category Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = stringResource(selectedCategory.displayNameRes),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.category)) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand dropdown",
                                        modifier = Modifier
                                            .rotate(if (categoryDropdownExpanded) 180f else 0f)
                                            .clickable { categoryDropdownExpanded = !categoryDropdownExpanded }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { categoryDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = categoryDropdownExpanded,
                                onDismissRequest = { categoryDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.6f)
                            ) {
                                ExpenseCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(stringResource(category.displayNameRes)) },
                                        onClick = {
                                            selectedCategory = category
                                            categoryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(stringResource(R.string.description_optional)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    1 -> {
                        OutlinedTextField(
                            value = incomeSource,
                            onValueChange = { incomeSource = it },
                            label = { Text(stringResource(R.string.source_placeholder)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    2 -> {
                        OutlinedTextField(
                            value = savingsGoal,
                            onValueChange = { savingsGoal = it },
                            label = { Text(stringResource(R.string.goal_name_label)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Date Picker row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(stringResource(R.string.transaction_date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(selectedDate.time),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(onClick = { datePickerDialog.show() }) {
                        Text(stringResource(R.string.select_date), color = PremiumPrimary)
                    }
                }

                if (showError) {
                    Text(
                        text = stringResource(R.string.err_valid_quick_add),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull()
                    val isValid = when (dialogTab) {
                        0 -> title.isNotBlank() && amt != null && amt > 0
                        1 -> title.isNotBlank() && amt != null && amt > 0 && incomeSource.isNotBlank()
                        2 -> title.isNotBlank() && amt != null && amt > 0
                        else -> false
                    }
                    
                    if (isValid && amt != null) {
                        when (dialogTab) {
                            0 -> viewModel.addTransaction(
                                title = title,
                                amount = amt,
                                type = TransactionType.EXPENSE,
                                category = selectedCategory,
                                description = description.ifBlank { null },
                                date = selectedDate.timeInMillis
                            )
                            1 -> viewModel.addTransaction(
                                title = title,
                                amount = amt,
                                type = TransactionType.INCOME,
                                sourceOrGoal = incomeSource,
                                date = selectedDate.timeInMillis
                            )
                            2 -> viewModel.addTransaction(
                                title = title,
                                amount = amt,
                                type = TransactionType.SAVING,
                                sourceOrGoal = savingsGoal.ifBlank { "General Savings" },
                                date = selectedDate.timeInMillis
                            )
                            else -> {}
                        }
                        onDismiss()
                    } else {
                        showError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    )
}*/
