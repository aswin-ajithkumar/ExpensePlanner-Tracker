package com.example.expenseplanner_tracker.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.expenseplanner_tracker.R
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.ui.ExpenseViewModel
import com.example.expenseplanner_tracker.ui.components.AccentOrange
import com.example.expenseplanner_tracker.ui.components.IncomeGreen
import com.example.expenseplanner_tracker.ui.components.PremiumCard
import com.example.expenseplanner_tracker.ui.components.MonthSwitcher
import kotlin.math.pow

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(viewModel: ExpenseViewModel, modifier: Modifier = Modifier) {
    val manualSavingsList = viewModel.filteredTransactions.filter { it.type == TransactionType.SAVING }
    val totalSavings = viewModel.totalSavings
    val totalIncome = viewModel.totalIncome

    var showAddDialog by remember { mutableStateOf(false) }

    // Budget Target Editor State
    var targetSavings by remember { mutableStateOf(viewModel.budgetSettings.value.savingsPercentage) }
    var targetLiving by remember { mutableStateOf(viewModel.budgetSettings.value.livingPercentage) }
    var targetEnt by remember { mutableStateOf(viewModel.budgetSettings.value.entertainmentPercentage) }

    val sumPercentage = targetSavings + targetLiving + targetEnt
    val isSumValid = sumPercentage == 100.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Month Switcher Header
        item {
            MonthSwitcher(
                selectedMonth = viewModel.selectedMonth.value,
                selectedYear = viewModel.selectedYear.value,
                onPreviousMonth = { viewModel.previousMonth() },
                onNextMonth = { viewModel.nextMonth() }
            )
        }

        // Savings Header Card
        item {
            PremiumCard(
                backgroundColor = IncomeGreen.copy(alpha = 0.1f),
                borderColor = IncomeGreen.copy(alpha = 0.3f)
            ) {
                Text(
                    text = stringResource(R.string.total_saved_amount_actual),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = IncomeGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format("₹%.2f", totalSavings),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = IncomeGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        id = R.string.savings_info,
                        String.format("₹%.2f", viewModel.totalManualSavings),
                        String.format("₹%.2f", viewModel.expenseSavings)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        // Budget Rule Planner Configuration
        item {
            Text(
                text = stringResource(R.string.budget_target_planner),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            PremiumCard {
                Text(
                    text = stringResource(R.string.distribute_income_percentages),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Sliders & Controls
                PercentageControlRow(
                    label = stringResource(R.string.savings_target),
                    value = targetSavings,
                    onValueChange = {
                        targetSavings = it
                        // Auto-adjust others to fit 100 if possible, or let the user adjust manually
                    }
                )

                PercentageControlRow(
                    label = stringResource(R.string.living_expenses_target),
                    value = targetLiving,
                    onValueChange = { targetLiving = it }
                )

                PercentageControlRow(
                    label = stringResource(R.string.entertainment_target),
                    value = targetEnt,
                    onValueChange = { targetEnt = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Percentage status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.current_sum, String.format("%.0f%%", sumPercentage)),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSumValid) IncomeGreen else MaterialTheme.colorScheme.error
                        )
                        if (!isSumValid) {
                            Text(
                                text = stringResource(R.string.err_percentages_sum),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.updateBudgetSettings(targetSavings, targetLiving, targetEnt)
                        },
                        enabled = isSumValid,
                        colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                    ) {
                        Text(stringResource(R.string.apply_targets))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Preset Buttons
                Text(
                    text = stringResource(R.string.quick_presets),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetButton(
                        text = stringResource(R.string.preset_standard),
                        onClick = {
                            targetLiving = 50.0
                            targetEnt = 30.0
                            targetSavings = 20.0
                            viewModel.updateBudgetSettings(20.0, 50.0, 30.0)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        text = stringResource(R.string.preset_frugal),
                        onClick = {
                            targetLiving = 70.0
                            targetEnt = 10.0
                            targetSavings = 20.0
                            viewModel.updateBudgetSettings(20.0, 70.0, 10.0)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        text = stringResource(R.string.preset_aggressive),
                        onClick = {
                            targetLiving = 40.0
                            targetEnt = 20.0
                            targetSavings = 40.0
                            viewModel.updateBudgetSettings(40.0, 40.0, 20.0)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Calculator Growth Projector
        item {
            Text(
                text = stringResource(R.string.savings_growth_projector),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            PremiumCard(
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ) {
                Text(
                    text = stringResource(R.string.compound_interest_estimator),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = AccentOrange
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.save_recommended_info, String.format("₹%.2f", viewModel.recommendedSavingsAmount)),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                val monthlySavings = viewModel.recommendedSavingsAmount
                if (monthlySavings <= 0) {
                    Text(
                        text = stringResource(R.string.enter_income_growth_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProjectionBlock(years = 1, monthly = monthlySavings)
                        ProjectionBlock(years = 5, monthly = monthlySavings)
                        ProjectionBlock(years = 10, monthly = monthlySavings)
                    }
                }
            }
        }

        // Manual Savings List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.manual_savings_log),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(stringResource(R.string.add_saving), fontSize = 12.sp)
                }
            }
        }

        if (manualSavingsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_manual_savings),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            items(manualSavingsList, key = { it.id }) { tx ->
                TransactionRow(
                    transaction = tx,
                    onDelete = { viewModel.deleteTransaction(tx) }
                )
            }
        }
    }

    // Add Saving Dialog
    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var goal by remember { mutableStateOf("") }
        var showError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.log_savings_manually), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.title_placeholder_saving)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text(stringResource(R.string.amount_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = { Text(stringResource(R.string.goal_name_placeholder)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showError) {
                        Text(
                            text = stringResource(R.string.err_valid_title_amount),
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
                        if (title.isNotBlank() && amt != null && amt > 0) {
                            viewModel.addTransaction(
                                title = title,
                                amount = amt,
                                type = TransactionType.SAVING,
                                sourceOrGoal = goal.ifBlank { "General Savings" }
                            )
                            showAddDialog = false
                        } else {
                            showError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                ) {
                    Text(stringResource(R.string.add))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun PercentageControlRow(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(text = String.format("%.0f%%", value), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = { if (value >= 5) onValueChange(value - 5) },
                enabled = value > 0
            ) {
                Text("-5%", fontWeight = FontWeight.Bold)
            }
            
            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange((it.toInt() / 5 * 5).toDouble()) }, // snap to 5% increments
                valueRange = 0f..100f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = IncomeGreen,
                    activeTrackColor = IncomeGreen
                )
            )

            TextButton(
                onClick = { if (value <= 95) onValueChange(value + 5) },
                enabled = value < 100
            ) {
                Text("+5%", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PresetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, modifier = Modifier.padding(8.dp))
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun ProjectionBlock(years: Int, monthly: Double) {
    val rate = 0.05
    val months = years * 12
    val monthlyRate = rate / 12

    // Compound formula: Future Value of Ordinary Annuity
    // FV = P * [((1 + r)^n - 1) / r]
    val futureValue = if (monthlyRate > 0) {
        monthly * (((1 + monthlyRate).pow(months) - 1) / monthlyRate)
    } else {
        monthly * months
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.width(90.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val yearLabel = if (years == 1) stringResource(R.string.label_year) else stringResource(R.string.label_years)
            Text(
                text = "$years $yearLabel",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format("₹%.0f", futureValue),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = IncomeGreen
            )
        }
    }
}
