package com.pennypilot.app.ui.recommendations

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.AllocationItem
import com.pennypilot.app.domain.model.MarketQuote
import com.pennypilot.app.domain.model.Recommendation
import com.pennypilot.app.domain.model.WhatIfResult
import com.pennypilot.app.ui.components.Callout
import com.pennypilot.app.ui.components.EmptyState
import com.pennypilot.app.ui.components.LoadingContent
import com.pennypilot.app.ui.components.OfflineBanner
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyDivider
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.components.StatTile
import com.pennypilot.app.ui.components.StatusPill
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatMoney
import com.pennypilot.app.ui.util.formatPercent

@Composable
fun RecommendationScreen(
    onBack: () -> Unit,
    viewModel: RecommendationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }
    LaunchedEffect(uiState.whatIfError) {
        uiState.whatIfError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onWhatIfErrorDismissed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Investment plan",
                subtitle = "Built from your own cash flow",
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
        val recommendation = uiState.recommendation
        when {
            uiState.isLoading && recommendation == null -> {
                LoadingContent(modifier = Modifier.padding(padding))
            }

            recommendation == null -> {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    title = "No plan yet",
                    description = "Import a statement or two and PennyPilot will build a " +
                        "suggestion from your real income and spending.",
                    modifier = Modifier.padding(padding),
                )
            }

            recommendation.status == "insufficient" -> {
                InsufficientContent(
                    recommendation = recommendation,
                    offline = uiState.offline,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }

            else -> {
                RecommendationContent(
                    recommendation = recommendation,
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }
        }
    }
}

@Composable
private fun RecommendationContent(
    recommendation: Recommendation,
    uiState: RecommendationUiState,
    viewModel: RecommendationViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    ) {
        if (uiState.offline) {
            item { OfflineBanner(text = "Showing the last plan we calculated") }
        }

        item { PlanHero(recommendation = recommendation) }

        if (recommendation.allocation.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Suggested allocation",
                    subtitle = "How the monthly surplus could be split",
                )
            }
            item { AllocationCard(recommendation.allocation) }
        }

        if (recommendation.market.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Market reference",
                    subtitle = "Daily refresh, prices only",
                )
            }
            item { MarketCard(recommendation.market) }
        }

        if (recommendation.notes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "What shaped this",
                    subtitle = "The assumptions behind the suggestion",
                )
            }
            items(recommendation.notes, key = { it.text }) { note ->
                val caution = note.kind == "caution"
                Callout(
                    icon = if (caution) Icons.Default.Warning else Icons.Default.Info,
                    text = note.text,
                    tint = if (caution) PennyTheme.colors.warning else MaterialTheme.colorScheme.primary,
                )
            }
        }

        item {
            SectionHeader(
                title = "What-if simulator",
                subtitle = "Change one number and see the difference",
            )
        }
        item {
            WhatIfCard(
                uiState = uiState,
                onSimulate = viewModel::simulate,
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recommendation.educationalDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun PlanHero(recommendation: Recommendation) {
    val context = recommendation.context ?: return
    val accent = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimaryContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = accent,
        contentColor = onAccent,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StatusPill(
                    text = "${recommendation.riskBand} risk",
                    color = onAccent.copy(alpha = 0.9f),
                )
                Text(
                    text = "${recommendation.riskScore}/100",
                    style = MaterialTheme.typography.labelLarge,
                    color = onAccent.copy(alpha = 0.8f),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Invest about ${formatMoney(context.investableMonthly)} a month",
                style = MaterialTheme.typography.headlineSmall,
                color = onAccent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = recommendation.allocationSummary
                    ?: "Based on your income, spending and risk tolerance.",
                style = MaterialTheme.typography.bodyMedium,
                color = onAccent.copy(alpha = 0.8f),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "Income",
                    value = formatMoney(context.monthlyIncome),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    tint = onAccent,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = "Spending",
                    value = formatMoney(context.monthlyExpenses),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    tint = onAccent,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Savings rate",
                    style = MaterialTheme.typography.labelMedium,
                    color = onAccent.copy(alpha = 0.8f),
                )
                Text(
                    text = context.savingsRate?.let { formatPercent(it * 100) } ?: "Not enough data",
                    style = MaterialTheme.typography.labelLarge,
                    color = onAccent,
                )
            }
        }
    }
}

@Composable
private fun AllocationCard(allocation: List<AllocationItem>) {
    val palette = PennyTheme.colors.chartPalette
    PennyCard {
        allocation.forEachIndexed { index, item ->
            AllocationRow(
                item = item,
                color = palette[index % palette.size],
            )
            if (index != allocation.lastIndex) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AllocationRow(item: AllocationItem, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = "${item.percentage}%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.14f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.rationale,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MarketCard(quotes: List<MarketQuote>) {
    PennyCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
        quotes.forEachIndexed { index, quote ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quote.name,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                    )
                    Text(
                        text = when (quote.status) {
                            "live" -> "Today"
                            "cached" -> "Last known"
                            else -> "Unavailable"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (quote.status == "unavailable") {
                            "—"
                        } else {
                            formatMoney(quote.price)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    quote.changePct?.let { change ->
                        Text(
                            text = if (change >= 0) {
                                "+${formatPercent(change)}"
                            } else {
                                formatPercent(change)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (change >= 0) PennyTheme.colors.income else PennyTheme.colors.expense,
                        )
                    }
                }
            }
            if (index != quotes.lastIndex) {
                PennyDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WhatIfCard(
    uiState: RecommendationUiState,
    onSimulate: (String, Double) -> Unit,
) {
    var selectedCategory by remember(uiState.categories) {
        mutableStateOf(uiState.categories.firstOrNull() ?: "")
    }
    var reductionText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val reduction = reductionText.toDoubleOrNull()
    val canSimulate = selectedCategory.isNotBlank() &&
        (reduction ?: 0.0) > 0 &&
        !uiState.whatIfLoading

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PennyCard {
            Text(
                text = "Cut a category, see the gap close",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "A simulation only. Nothing in your records changes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    if (uiState.categories.isNotEmpty()) expanded = !expanded
                },
            ) {
                OutlinedTextField(
                    value = selectedCategory.ifBlank { "Choose a category" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    singleLine = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    uiState.categories.forEach { candidate ->
                        DropdownMenuItem(
                            text = { Text(candidate) },
                            onClick = {
                                selectedCategory = candidate
                                expanded = false
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = reductionText,
                onValueChange = { value ->
                    reductionText = value.filter { it.isDigit() || it == '.' }
                },
                label = { Text("Monthly reduction") },
                prefix = { Text("₹") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (canSimulate) onSimulate(selectedCategory, reduction ?: 0.0)
                },
                enabled = canSimulate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                if (uiState.whatIfLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulating…")
                } else {
                    Text("Simulate")
                }
            }
        }

        uiState.whatIfResult?.let { result ->
            WhatIfResultCard(result)
        }
    }
}

@Composable
private fun WhatIfResultCard(result: WhatIfResult) {
    val currentRate = result.original.savingsRate ?: 0.0
    val newRate = result.simulated.savingsRate ?: 0.0
    val delta = result.impact.additionalMonthlyInvestable
    val improved = delta > 0

    PennyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.category,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "If you cut ${formatMoney(result.monthlyReduction)} a month",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                text = if (improved) "Better" else "No change",
                color = if (improved) PennyTheme.colors.income else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResultMetric(
                label = "Monthly expenses",
                before = formatMoney(result.original.monthlyExpenses),
                after = formatMoney(result.simulated.monthlyExpenses),
                modifier = Modifier.weight(1f),
            )
            ResultMetric(
                label = "Monthly savings",
                before = formatMoney(result.original.monthlySavings),
                after = formatMoney(result.simulated.monthlySavings),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Savings rate",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { newRate.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = PennyTheme.colors.income,
            trackColor = PennyTheme.colors.income.copy(alpha = 0.14f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${formatPercent(currentRate * 100)} → ${formatPercent(newRate * 100)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))
        PennyDivider()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "+${formatMoney(result.impact.annualisedExtraInvestable)} extra investable per year",
            style = MaterialTheme.typography.titleSmall,
            color = PennyTheme.colors.income,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = result.narrative,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ResultMetric(
    label: String,
    before: String,
    after: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = before,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = after,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun InsufficientContent(
    recommendation: Recommendation,
    offline: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (offline) {
            OfflineBanner(text = "You are offline")
            Spacer(modifier = Modifier.height(20.dp))
        }
        EmptyState(
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            title = "Not enough history yet",
            description = recommendation.insufficientReason
                ?: "Import one or two more statements so PennyPilot can see a full month.",
        )
        Spacer(modifier = Modifier.height(16.dp))
        PennyCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Current risk appetite",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "${recommendation.riskBand} · ${recommendation.riskScore}/100",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
