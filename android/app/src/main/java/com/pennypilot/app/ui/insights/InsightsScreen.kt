package com.pennypilot.app.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.CategoryBreakdownItem
import com.pennypilot.app.domain.model.InsightsSummary
import com.pennypilot.app.domain.model.MonthTrend
import com.pennypilot.app.ui.components.CategoryAvatar
import com.pennypilot.app.ui.components.EmptyState
import com.pennypilot.app.ui.components.LoadingContent
import com.pennypilot.app.ui.components.NoWindowInsets
import com.pennypilot.app.ui.components.OfflineBanner
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.components.StatTile
import com.pennypilot.app.ui.components.categoryTint
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatMoney
import com.pennypilot.app.ui.util.formatMonthLabel
import com.pennypilot.app.ui.util.formatPercent

@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel = hiltViewModel(),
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
        contentWindowInsets = NoWindowInsets,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Insights",
                subtitle = uiState.summary?.let { formatMonthLabel(it.month) } ?: "Your money, in context",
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
            uiState.isLoading && uiState.summary == null -> {
                LoadingContent(modifier = Modifier.padding(padding))
            }

            uiState.summary == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Default.Insights,
                        title = "No insights yet",
                        description = "Upload a bank statement to see your monthly " +
                            "income, spending and savings picture.",
                    )
                }
            }

            else -> {
                val summary = checkNotNull(uiState.summary)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                ) {
                    if (uiState.offline) {
                        item { OfflineBanner("Offline · showing the last fetched insights") }
                    }
                    item { SummaryHero(summary = summary) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                label = "Income",
                                value = formatMoney(summary.income),
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                tint = PennyTheme.colors.income,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = "Expenses",
                                value = formatMoney(summary.expenses),
                                icon = Icons.AutoMirrored.Filled.TrendingDown,
                                tint = PennyTheme.colors.expense,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (uiState.trends.isNotEmpty()) {
                        item {
                            PennyCard {
                                SectionHeader(
                                    title = "Monthly trends",
                                    subtitle = "Income and spending, last ${uiState.trends.size} months",
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                TrendChart(trends = uiState.trends)
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Legend(color = PennyTheme.colors.income, label = "Income")
                                    Legend(color = PennyTheme.colors.expense, label = "Expenses")
                                }
                            }
                        }
                    }
                    if (uiState.breakdown.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Where it goes",
                                subtitle = "Spending by category this month",
                            )
                        }
                        item {
                            PennyCard {
                                uiState.breakdown.take(7).forEachIndexed { index, item ->
                                    CategoryRow(item = item)
                                    if (index != uiState.breakdown.take(7).lastIndex) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryHero(summary: InsightsSummary) {
    val positive = summary.savings >= 0
    val accent = if (positive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.error
    }
    PennyCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentPadding = PaddingValues(20.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saved this month",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (positive) formatMoney(summary.savings) else "−${formatMoney(-summary.savings)}",
                    style = MaterialTheme.typography.displaySmall,
                    color = accent,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${summary.transactionCount} transactions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                )
            }
            summary.savingsRate?.let { rate ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = "${formatPercent(rate * 100, 0)} saved",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            HeroMetric(label = "Money in", value = formatMoney(summary.income))
            HeroMetric(label = "Money out", value = formatMoney(summary.expenses))
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun TrendChart(trends: List<MonthTrend>) {
    val maxValue = (trends.maxOfOrNull { maxOf(it.income, it.expenses) } ?: 0.0).coerceAtLeast(1.0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        trends.forEach { trend ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    TrendBar(
                        fraction = (trend.income / maxValue).toFloat(),
                        color = PennyTheme.colors.income,
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    TrendBar(
                        fraction = (trend.expenses / maxValue).toFloat(),
                        color = PennyTheme.colors.expense,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = trendMonthLabel(trend.month),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TrendBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .width(9.dp)
            .fillMaxHeight(fraction.coerceIn(0.02f, 1f))
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            .background(color),
    )
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryRow(item: CategoryBreakdownItem) {
    val tint = categoryTint(item.category)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryAvatar(category = item.category, size = 34.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = item.category,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatMoney(item.amount),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatPercent(item.percentage),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(44.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (item.percentage / 100.0).coerceIn(0.0, 1.0).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = tint,
            trackColor = tint.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round,
        )
    }
}

internal fun trendMonthLabel(month: String): String {
    val parts = month.split("-")
    return if (parts.size == 2) parts[1] + "/" + parts[0].takeLast(2) else month
}
