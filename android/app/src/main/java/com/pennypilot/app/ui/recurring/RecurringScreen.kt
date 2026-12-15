package com.pennypilot.app.ui.recurring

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.RecurringItem
import com.pennypilot.app.ui.components.CategoryAvatar
import com.pennypilot.app.ui.components.EmptyState
import com.pennypilot.app.ui.components.LoadingContent
import com.pennypilot.app.ui.components.OfflineBanner
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.components.StatusPill
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatMoney
import com.pennypilot.app.ui.util.formatPercent
import com.pennypilot.app.ui.util.formatShortDate

@Composable
fun RecurringScreen(
    onBack: () -> Unit,
    viewModel: RecurringViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Recurring & EMIs",
                subtitle = "Money already committed",
                onBack = onBack,
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when {
            uiState.isLoading && uiState.items.isEmpty() -> {
                LoadingContent(modifier = Modifier.padding(padding))
            }

            uiState.items.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Default.Repeat,
                        title = "No recurring charges detected",
                        description = "Subscriptions, rent and EMIs that repeat every " +
                            "month will appear here once there is enough history.",
                    )
                }
            }

            else -> {
                val committed = uiState.items.sumOf { it.amount }
                val emiCount = uiState.items.count { it.kind == "emi" }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                ) {
                    if (uiState.offline) {
                        item { OfflineBanner("Offline · showing the last fetched detections") }
                    }
                    item {
                        CommittedCard(
                            committed = committed,
                            count = uiState.items.size,
                            emiCount = emiCount,
                        )
                    }
                    item {
                        SectionHeader(
                            title = "Commitments",
                            subtitle = "Detected from your transaction history",
                        )
                    }
                    items(uiState.items, key = { it.transactionId }) { item ->
                        RecurringCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun CommittedCard(committed: Double, count: Int, emiCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Committed each cycle",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatMoney(committed),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$count active · $emiCount ${if (emiCount == 1) "EMI" else "EMIs"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
private fun RecurringCard(item: RecurringItem) {
    val isEmi = item.kind == "emi"
    val accent = if (isEmi) MaterialTheme.colorScheme.error else PennyTheme.colors.income
    PennyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryAvatar(category = item.category, size = 38.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.category} · every ${item.intervalDays} days · ${item.occurrences}×",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "−${formatMoney(item.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(text = if (isEmi) "EMI" else "Recurring", color = accent)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Next expected ${formatShortDate(item.nextExpectedDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${formatPercent(item.confidence * 100, 0)} confidence",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
