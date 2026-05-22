package com.example.expenseplanner_tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expenseplanner_tracker.model.ExpenseCategory
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.ui.ExpenseViewModel
import com.example.expenseplanner_tracker.ui.components.*
import com.example.expenseplanner_tracker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier,
    onQuickAddClick: () -> Unit = {}
) {
    val totalIncome = viewModel.totalIncome
    val totalSavings = viewModel.totalSavings
    val totalSpending = viewModel.totalSpending
    val remainingSpendable = viewModel.remainingToSpend
    val carryOver = viewModel.carryOverBalance
    val currentMonthNet = totalIncome - viewModel.totalExpenses - viewModel.totalManualSavings
    val netDisposable = carryOver + currentMonthNet

    val recSavings = viewModel.recommendedSavingsAmount
    val recSpend = viewModel.recommendedSpendAmount

    // 1. Calculate cumulative transaction values for the Bezier chart
    val points = remember(viewModel.transactions, viewModel.selectedMonth.value, viewModel.selectedYear.value) {
        val start = viewModel.getSelectedMonthStart()
        val end = viewModel.getSelectedMonthEnd()
        val monthTx = viewModel.transactions.filter { it.date in start..end }.sortedBy { it.date }
        if (monthTx.isEmpty()) {
            listOf(0f, 0f, 0f)
        } else {
            var runningBalance = viewModel.carryOverBalance
            val list = mutableListOf<Float>()
            list.add(runningBalance.toFloat())
            for (tx in monthTx) {
                when (tx.type) {
                    TransactionType.INCOME -> runningBalance += tx.amount
                    TransactionType.EXPENSE -> runningBalance -= tx.amount
                    TransactionType.SAVING -> runningBalance -= tx.amount
                }
                list.add(runningBalance.toFloat())
            }
            if (list.size < 2) {
                list.add(runningBalance.toFloat())
            }
            list
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // Mockup Header with logo on left, notifications on right
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WavyLogo(color = PremiumPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Finance Planner",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                IconButton(onClick = {}) {
                    Box {
                        /*Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alerts",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6359E9))
                                .align(Alignment.TopEnd)
                        )*/
                    }
                }
            }
        }

        // Date selection MonthSwitcher
        item {
            MonthSwitcher(
                selectedMonth = viewModel.selectedMonth.value,
                selectedYear = viewModel.selectedYear.value,
                onPreviousMonth = { viewModel.previousMonth() },
                onNextMonth = { viewModel.nextMonth() }
            )
        }

        // Balance graphical presentation card
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Your balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text = String.format("₹%,.2f", netDisposable),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = String.format("Max: ₹%,.2f", points.maxOrNull() ?: 0f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Bezier Line Chart
                CurveLineChart(
                    points = points,
                    lineColor = PremiumPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                // Timeframe Filter Buttons
                val periods = listOf("1H", "1D", "1W", "1M", "1Y", "All")
                var selectedPeriod by remember { mutableStateOf("1D") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    periods.forEach { period ->
                        val isSelected = period == selectedPeriod
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { selectedPeriod = period }
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) PremiumPrimary else Color.White.copy(alpha = 0.5f)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(PremiumPrimary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dashboard Mockup 2x2 widget layout
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Row 1: Transactions & Active Balance credit-card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Total transactions (left)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(PremiumPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TrendingUpIcon(
                                        modifier = Modifier.size(20.dp),
                                        tint = PremiumPrimary
                                    )
                                }
                                Text(
                                    text = "${viewModel.filteredTransactions.size}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = "Total transactions",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "This month",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }

                    // Active balance Credit Card (right)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(PremiumCardGradStart, PremiumCardGradEnd)
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MastercardLogo()
                                WavyLogo(
                                    color = Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp, 16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Active balance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = String.format("₹%,.2f", remainingSpendable),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChipIcon()
                                Text(
                                    text = "06/25",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // Row 2: Limit Ring Indicator & Send CTA Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Limit Radial Card (left)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumSurface)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val limitPercent = if (recSpend > 0) (totalSpending / recSpend).toFloat() else 0f
                            RadialProgressIndicator(
                                progress = limitPercent,
                                color = PremiumLimitOrange,
                                trackColor = Color(0xFF1E2436),
                                label = "Limit",
                                percentText = String.format("%.0f%%", limitPercent * 100)
                            )
                        }
                    }

                    // Send Action Card (right)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .clickable { onQuickAddClick() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Log transaction or view breakdown below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Send",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.05f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Quick add transaction",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Donut Breakdown chart
        item {
            Text(
                text = "Distribution Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            PremiumCard(backgroundColor = PremiumSurface, borderColor = Color.Transparent) {
                val living = viewModel.livingExpenses.toFloat()
                val ent = viewModel.entertainmentExpenses.toFloat()
                val household = viewModel.householdExpenses.toFloat()
                val others = viewModel.otherExpenses.toFloat()
                val sav = totalSavings.toFloat()

                DonutChart(
                    values = listOf(sav, living, ent, household, others),
                    colors = listOf(IncomeGreen, LivingBlue, EntertainmentPurple, HouseholdPink, OthersTeal),
                    labels = listOf("Savings", "Living Expenses", "Entertainment", "Household Expenses", "Others"),
                    centerLabel = "Total Tracked",
                    centerValue = String.format("₹%.2f", sav + living + ent + household + others)
                )
            }
        }

        // Recent activity list
        item {
            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        val recentTx = viewModel.filteredTransactions.take(5)
        if (recentTx.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions recorded for this month.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            items(recentTx, key = { it.id }) { tx ->
                TransactionRow(
                    transaction = tx,
                    onDelete = { viewModel.deleteTransaction(tx) }
                )
            }
        }
    }
}

@Composable
fun MiniStatBlock(label: String, value: String, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    showDate: Boolean = transaction.type == TransactionType.EXPENSE,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val formattedDate = formatter.format(Date(transaction.date))

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = PremiumSurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                if (!transaction.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showDate) {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    }
                    
                    val badgeText = when (transaction.type) {
                        TransactionType.INCOME -> transaction.sourceOrGoal ?: "Income"
                        TransactionType.EXPENSE -> transaction.category?.displayName ?: "Expense"
                        TransactionType.SAVING -> "Manual Saving"
                    }
                    val badgeColor = when (transaction.type) {
                        TransactionType.INCOME -> IncomeGreen
                        TransactionType.EXPENSE -> {
                            when (transaction.category) {
                                ExpenseCategory.SAVINGS -> IncomeGreen
                                ExpenseCategory.LIVING_EXPENSES -> LivingBlue
                                ExpenseCategory.ENTERTAINMENT -> EntertainmentPurple
                                ExpenseCategory.HOUSEHOLD_EXPENSES -> HouseholdPink
                                ExpenseCategory.OTHERS -> OthersTeal
                                else -> Color.Gray
                            }
                        }
                        TransactionType.SAVING -> IncomeGreen
                    }
                    
                    Box(
                        modifier = Modifier
                            .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val prefix = when (transaction.type) {
                    TransactionType.INCOME -> "+"
                    TransactionType.EXPENSE -> "-"
                    TransactionType.SAVING -> "+"
                }
                val textColor = when (transaction.type) {
                    TransactionType.INCOME -> IncomeGreen
                    TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
                    TransactionType.SAVING -> IncomeGreen
                }
                Text(
                    text = String.format("%s₹%.2f", prefix, transaction.amount),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    modifier = Modifier.padding(end = 8.dp)
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Text(text = "✕", color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
