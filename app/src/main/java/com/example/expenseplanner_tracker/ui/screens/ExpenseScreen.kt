package com.example.expenseplanner_tracker.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.expenseplanner_tracker.R
import com.example.expenseplanner_tracker.model.ExpenseCategory
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.model.displayNameRes
import com.example.expenseplanner_tracker.ui.ExpenseViewModel
import com.example.expenseplanner_tracker.ui.components.*
import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import com.example.expenseplanner_tracker.ui.theme.*
import com.example.expenseplanner_tracker.util.PdfExporter
import com.example.expenseplanner_tracker.util.LocalActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(viewModel: ExpenseViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val coroutineScope = rememberCoroutineScope()

    val expenseList = viewModel.filteredTransactions.filter { it.type == TransactionType.EXPENSE }
    val totalExpenses = viewModel.totalExpenses
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    val pdfSuccessMsg = stringResource(R.string.toast_pdf_success)
    val pdfFailedMsg = stringResource(R.string.toast_pdf_failed)

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val success = withContext(Dispatchers.IO) {
                    PdfExporter.exportMonthlyData(
                        context = context,
                        uri = uri,
                        transactions = viewModel.filteredTransactions,
                        month = viewModel.selectedMonth.value,
                        year = viewModel.selectedYear.value,
                        totalIncome = viewModel.totalIncome,
                        totalExpenses = totalExpenses,
                        totalSavings = viewModel.totalSavings,
                        livingExpenses = viewModel.livingExpenses,
                        entertainmentExpenses = viewModel.entertainmentExpenses,
                        householdExpenses = viewModel.householdExpenses,
                        otherExpenses = viewModel.otherExpenses
                    )
                }
                if (success) {
                    Toast.makeText(context, pdfSuccessMsg, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, pdfFailedMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            // Month Switcher Header + Export Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MonthSwitcher(
                            selectedMonth = viewModel.selectedMonth.value,
                            selectedYear = viewModel.selectedYear.value,
                            onPreviousMonth = { viewModel.previousMonth() },
                            onNextMonth = { viewModel.nextMonth() }
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val monthNames = listOf(
                                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
                            )
                            val monthName = monthNames.getOrElse(viewModel.selectedMonth.value) { "Month" }
                            val filename = "Expense_Report_${monthName}_${viewModel.selectedYear.value}.pdf"
                            exportPdfLauncher.launch(filename)
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), CircleShape)
                    ) {
                        ExportIcon(
                            modifier = Modifier.size(20.dp),
                            tint = PremiumPrimary
                        )
                    }
                }
            }

            // Summary Card
            item {
                PremiumCard(
                    backgroundColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = stringResource(R.string.total_recorded_expenses),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format("₹%.2f", totalExpenses),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.expense_breakdown),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryBreakdownCard(
                            title = stringResource(ExpenseCategory.SAVINGS.displayNameRes),
                            amount = viewModel.expenseSavings,
                            color = IncomeGreen,
                            modifier = Modifier.weight(1f)
                        )
                        CategoryBreakdownCard(
                            title = stringResource(ExpenseCategory.LIVING_EXPENSES.displayNameRes),
                            amount = viewModel.livingExpenses,
                            color = LivingBlue,
                            modifier = Modifier.weight(1f)
                        )
                        CategoryBreakdownCard(
                            title = stringResource(ExpenseCategory.ENTERTAINMENT.displayNameRes),
                            amount = viewModel.entertainmentExpenses,
                            color = EntertainmentPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Expenses Header
            item {
                Text(
                    text = stringResource(R.string.tracked_expenses),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (expenseList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_expenses_recorded),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                items(expenseList, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        onDelete = { transactionToDelete = tx }
                    )
                }
            }
        }         // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.record_expense))
        }

        // Add Expense Dialog
        if (showAddDialog) {
            var title by remember { mutableStateOf("") }
            var amountStr by remember { mutableStateOf("") }
            var selectedCategory by remember { mutableStateOf(ExpenseCategory.LIVING_EXPENSES) }
            var dropdownExpanded by remember { mutableStateOf(false) }
            var showError by remember { mutableStateOf(false) }
            var description by remember { mutableStateOf("") }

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
                title = { Text(stringResource(R.string.record_expense), fontWeight = FontWeight.Bold) },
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

                        // Category Dropdown Selection Box
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = stringResource(selectedCategory.displayNameRes),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.classification_group)) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand dropdown",
                                        modifier = Modifier
                                            .rotate(if (dropdownExpanded) 180f else 0f)
                                            .clickable { dropdownExpanded = !dropdownExpanded }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { dropdownExpanded = true }
                            )
                            
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.7f)
                            ) {
                                ExpenseCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(stringResource(category.displayNameRes)) },
                                        onClick = {
                                            selectedCategory = category
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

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

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(stringResource(R.string.description_optional)) },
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
                                    type = TransactionType.EXPENSE,
                                    category = selectedCategory,
                                    date = selectedDate.timeInMillis,
                                    description = description.ifBlank { null }
                                )
                                showAddDialog = false
                            } else {
                                showError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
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
                title = { Text(stringResource(R.string.delete_expense_title), fontWeight = FontWeight.Bold) },
                text = { Text(stringResource(R.string.delete_expense_message)) },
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

@SuppressLint("DefaultLocale")
@Composable
fun CategoryBreakdownCard(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(color.copy(alpha = 0.2f))
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format("₹%.2f", amount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
