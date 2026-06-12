package com.example.expenseplanner_tracker.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.ui.ExpenseViewModel
import com.example.expenseplanner_tracker.ui.components.IncomeGreen
import com.example.expenseplanner_tracker.ui.components.PremiumCard
import com.example.expenseplanner_tracker.ui.components.MonthSwitcher
import android.app.DatePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.expenseplanner_tracker.R
import com.example.expenseplanner_tracker.util.LocalActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeScreen(viewModel: ExpenseViewModel, modifier: Modifier = Modifier) {
    val incomeList = viewModel.filteredTransactions.filter { it.type == TransactionType.INCOME }
    val totalIncome = viewModel.totalIncome

    var showAddDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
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

        // Summary Card
        item {
            PremiumCard(
                backgroundColor = IncomeGreen.copy(alpha = 0.1f),
                borderColor = IncomeGreen.copy(alpha = 0.3f)
            ) {
                Text(
                    text = stringResource(R.string.total_recorded_income),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = IncomeGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format("₹%.2f", totalIncome),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IncomeGreen
                )
            }
        }

        // Incomes Header
        item {
            Text(
                text = stringResource(R.string.income_streams),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (incomeList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_income_recorded),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            } else {
                items(incomeList, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        onDelete = { transactionToDelete = tx }
                    )
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = IncomeGreen,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_income_source))
        }

        // Add Income Dialog
        if (showAddDialog) {
            var title by remember { mutableStateOf("") }
            var amountStr by remember { mutableStateOf("") }
            var source by remember { mutableStateOf("") }
            var showError by remember { mutableStateOf(false) }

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

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(stringResource(R.string.add_income_source), fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(stringResource(R.string.title_placeholder_income)) },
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
                            value = source,
                            onValueChange = { source = it },
                            label = { Text(stringResource(R.string.source_category_placeholder)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Elegant read-only Date field with a select button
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
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            TextButton(onClick = { datePickerDialog.show() }) {
                                Text(stringResource(R.string.select_date))
                            }
                        }

                        if (showError) {
                            Text(
                                text = stringResource(R.string.err_valid_title_amount_source),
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
                            if (title.isNotBlank() && amt != null && amt > 0 && source.isNotBlank()) {
                                viewModel.addTransaction(
                                    title = title,
                                    amount = amt,
                                    type = TransactionType.INCOME,
                                    sourceOrGoal = source,
                                    date = selectedDate.timeInMillis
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

        // Delete Confirmation Dialog
        transactionToDelete?.let { tx ->
            AlertDialog(
                onDismissRequest = { transactionToDelete = null },
                title = { Text(stringResource(R.string.delete_income_title), fontWeight = FontWeight.Bold) },
                text = { Text(stringResource(R.string.delete_income_message)) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteTransaction(tx)
                            transactionToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { transactionToDelete = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}
