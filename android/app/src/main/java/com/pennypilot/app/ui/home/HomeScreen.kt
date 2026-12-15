package com.pennypilot.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.Alert
import com.pennypilot.app.domain.model.Transaction
import com.pennypilot.app.ui.components.BrandMark
import com.pennypilot.app.ui.components.CategoryAvatar
import com.pennypilot.app.ui.components.EmptyState
import com.pennypilot.app.ui.components.LoadingContent
import com.pennypilot.app.ui.components.MoneyText
import com.pennypilot.app.ui.components.NoWindowInsets
import com.pennypilot.app.ui.components.OfflineBanner
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyDivider
import com.pennypilot.app.ui.components.QuickActionTile
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatDateHeading
import com.pennypilot.app.ui.util.formatMoney
import com.pennypilot.app.ui.util.greetingFor
import java.time.LocalDate

@Composable
fun HomeScreen(
    onUploadClick: () -> Unit,
    onStatementsClick: () -> Unit,
    onRiskClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }

    Scaffold(
        contentWindowInsets = NoWindowInsets,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeHeader(
                onStatementsClick = onStatementsClick,
                onRefresh = viewModel::refresh,
                onLogout = onLogout,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onUploadClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Upload") },
            )
        },
    ) { padding ->
        val monthPrefix = remember { LocalDate.now().toString().substring(0, 7) }
        val monthTransactions = uiState.transactions.filter { it.date.startsWith(monthPrefix) }
        val monthIncome = monthTransactions
            .filter { it.transactionType == "credit" }
            .sumOf { it.amount }
        val monthExpenses = monthTransactions
            .filter { it.transactionType != "credit" }
            .sumOf { it.amount }
        val groups = uiState.transactions.groupBy { it.date }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                QuickActionsRow(
                    onUploadClick = onUploadClick,
                    onStatementsClick = onStatementsClick,
                    onRiskClick = onRiskClick,
                )
            }

            if (uiState.offline) {
                item {
                    OfflineBanner("Offline · showing your cached transactions")
                }
            }

            if (monthTransactions.isNotEmpty()) {
                item {
                    MonthOverviewCard(
                        income = monthIncome,
                        expenses = monthExpenses,
                        partial = uiState.hasMore,
                    )
                }
            }

            if (uiState.alerts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Needs attention",
                        subtitle = "Budgets and payments coming up",
                    )
                }
                items(uiState.alerts, key = { it.title + it.message }) { alert ->
                    AlertCard(alert = alert)
                }
            }

            item {
                SectionHeader(
                    title = "Activity",
                    subtitle = if (uiState.total > 0) {
                        "${uiState.total} transactions"
                    } else {
                        "Your latest transactions"
                    },
                )
            }

            item {
                CategoryFilterRow(
                    options = uiState.categoryOptions,
                    selected = uiState.categoryFilter,
                    onSelect = viewModel::setCategoryFilter,
                )
            }

            when {
                uiState.isLoading && uiState.transactions.isEmpty() -> {
                    item { LoadingContent(modifier = Modifier.height(220.dp)) }
                }

                uiState.transactions.isEmpty() -> {
                    item {
                        EmptyState(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "No transactions yet",
                            description = "Upload a bank statement and PennyPilot will " +
                                "extract and categorise every transaction for you.",
                            actionLabel = "Upload statement",
                            onAction = onUploadClick,
                        )
                    }
                }

                else -> {
                    groups.forEach { (date, dayTransactions) ->
                        item(key = "heading-$date") {
                            Text(
                                text = formatDateHeading(date),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, start = 2.dp),
                            )
                        }
                        item(key = "day-$date") {
                            PennyCard(
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                            ) {
                                dayTransactions.forEachIndexed { index, transaction ->
                                    TransactionRow(
                                        transaction = transaction,
                                        onClick = { selectedTransaction = transaction },
                                    )
                                    if (index != dayTransactions.lastIndex) {
                                        PennyDivider()
                                    }
                                }
                            }
                        }
                    }
                    if (uiState.hasMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                            LaunchedEffect(Unit) { viewModel.loadMore() }
                        }
                    }
                }
            }
        }
    }

    selectedTransaction?.let { transaction ->
        CategoryCorrectionDialog(
            transaction = transaction,
            choices = uiState.categoryOptions,
            onDismiss = { selectedTransaction = null },
            onConfirm = { category ->
                viewModel.updateCategory(transaction.id, category)
                selectedTransaction = null
            },
        )
    }
}

@Composable
private fun HomeHeader(
    onStatementsClick: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PennyPilot AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = greetingFor(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onStatementsClick) {
                Icon(Icons.Default.History, contentDescription = "Statement history")
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Refresh") },
                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onRefresh()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Log out") },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        },
                        onClick = {
                            menuOpen = false
                            onLogout()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onUploadClick: () -> Unit,
    onStatementsClick: () -> Unit,
    onRiskClick: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        QuickActionTile(
            icon = Icons.Default.Add,
            label = "Upload",
            onClick = onUploadClick,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = Icons.Default.Description,
            label = "Statements",
            onClick = onStatementsClick,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = Icons.Default.Flag,
            label = "Risk plan",
            onClick = onRiskClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MonthOverviewCard(
    income: Double,
    expenses: Double,
    partial: Boolean,
) {
    val net = income - expenses
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "This month",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatMoney(net),
                style = MaterialTheme.typography.displaySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (net >= 0) "left after spending" else "more spent than earned",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column {
                    Text(
                        text = "Money in",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                    )
                    Text(
                        text = formatMoney(income),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Column {
                    Text(
                        text = "Money out",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                    )
                    Text(
                        text = formatMoney(expenses),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
            if (partial) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Based on the transactions loaded so far",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Composable
private fun AlertCard(alert: Alert) {
    val isWarning = alert.severity == "warning"
    val tint = if (isWarning) MaterialTheme.colorScheme.error else PennyTheme.colors.warning
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = tint.copy(alpha = 0.08f),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.Info,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = tint,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    options: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
) {
    val allOptions = listOf(null as String?) + options
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(allOptions.size) { index ->
            val category = allOptions[index]
            val isSelected = selected == category
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(category) },
                label = { Text(category ?: "All") },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryAvatar(category = transaction.category)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildString {
                    append(transaction.category)
                    if (transaction.isRecurring) append("  ·  Recurring")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        MoneyText(
            amount = transaction.amount,
            isCredit = transaction.transactionType == "credit",
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun CategoryCorrectionDialog(
    transaction: Transaction,
    choices: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var selected by remember(transaction.id) { mutableStateOf(transaction.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text("Recategorise") },
        text = {
            Column {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(choices, key = { it }) { choice ->
                        val isSelected = choice == selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .clickable { selected = choice }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CategoryAvatar(category = choice, size = 30.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = choice,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                enabled = selected.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
