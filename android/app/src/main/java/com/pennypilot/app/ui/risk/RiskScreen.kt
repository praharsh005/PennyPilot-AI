package com.pennypilot.app.ui.risk

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.RiskFactor
import com.pennypilot.app.domain.model.RiskProfile
import com.pennypilot.app.domain.model.RiskQuestion
import com.pennypilot.app.ui.components.Callout
import com.pennypilot.app.ui.components.EmptyState
import com.pennypilot.app.ui.components.LoadingContent
import com.pennypilot.app.ui.components.NoWindowInsets
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyDivider
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.components.StatusPill
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatMoney
import com.pennypilot.app.ui.util.formatPercent

@Composable
fun RiskScreen(
    onBack: () -> Unit,
    onOpenRecommendations: () -> Unit,
    viewModel: RiskViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }

    val showingQuestionnaire = uiState.questions != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Risk profile",
                subtitle = if (showingQuestionnaire) {
                    "A one-minute check-in"
                } else {
                    "Tolerance, score and safe borrowing"
                },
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
            uiState.isLoading && uiState.profile == null && uiState.questions == null -> {
                LoadingContent(modifier = Modifier.padding(padding))
            }

            showingQuestionnaire -> {
                QuestionnaireContent(
                    questions = checkNotNull(uiState.questions),
                    answers = uiState.answers,
                    isSubmitting = uiState.isSubmitting,
                    onSelect = viewModel::selectAnswer,
                    onSubmit = viewModel::submit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }

            uiState.profile == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Default.Shield,
                        title = "No assessment available",
                        description = "Upload a statement first, then complete the " +
                            "questionnaire to see your risk profile.",
                    )
                }
            }

            else -> {
                ProfileContent(
                    profile = checkNotNull(uiState.profile),
                    onOpenRecommendations = onOpenRecommendations,
                    onRetake = viewModel::retakeQuestionnaire,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }
        }
    }
}

@Composable
private fun QuestionnaireContent(
    questions: List<RiskQuestion>,
    answers: Map<String, String>,
    isSubmitting: Boolean,
    onSelect: (questionId: String, optionId: String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allAnswered = answers.size >= questions.size
    val progress = if (questions.isEmpty()) 0f else answers.size.toFloat() / questions.size

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item {
            Column {
                Text(
                    text = "How you feel about risk",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your score combines these answers with how you actually " +
                        "spend, so it reflects both preference and behaviour.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    strokeCap = StrokeCap.Round,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${answers.size} of ${questions.size} answered",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(questions, key = { it.id }) { question ->
            QuestionCard(
                number = questions.indexOf(question) + 1,
                question = question,
                selectedOptionId = answers[question.id],
                onSelect = { onSelect(question.id, it) },
            )
        }
        item {
            Button(
                onClick = onSubmit,
                enabled = allAnswered && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scoring…")
                } else {
                    Text(if (allAnswered) "Get my risk score" else "Answer every question to continue")
                }
            }
        }
        item {
            Text(
                text = "This is an educational estimate, not a credit assessment.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun QuestionCard(
    number: Int,
    question: RiskQuestion,
    selectedOptionId: String?,
    onSelect: (String) -> Unit,
) {
    PennyCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = question.text,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        question.options.forEach { option ->
            OptionRow(
                label = option.label,
                selected = option.id == selectedOptionId,
                onClick = { onSelect(option.id) },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) primary else Color.Transparent)
                    .then(
                        if (selected) {
                            Modifier
                        } else {
                            Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ProfileContent(
    profile: RiskProfile,
    onOpenRecommendations: () -> Unit,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = bandColor(profile.band)
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item { ScoreHero(profile = profile, color = color) }
        item {
            Text(
                text = profile.summary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Button(
                onClick = onOpenRecommendations,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View investment plan")
            }
        }
        item { ToleranceCard(profile = profile) }
        item { LoanCard(profile = profile) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onRetake) {
                    Text("Retake questionnaire")
                }
            }
        }
        item {
            SectionHeader(
                title = "What shapes your score",
                subtitle = "Each factor nudges the result up or down",
            )
        }
        items(profile.factors, key = { it.name }) { factor ->
            FactorRow(factor = factor)
        }
        item {
            Callout(
                icon = Icons.Default.Info,
                text = "Scores and loan estimates are educational. Lenders use their " +
                    "own policies and credit checks.",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ScoreHero(profile: RiskProfile, color: Color) {
    PennyCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentPadding = PaddingValues(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScoreGauge(score = profile.score, color = color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Risk appetite",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )
            Text(
                text = profile.band,
                style = MaterialTheme.typography.headlineSmall,
                color = color,
            )
            profile.income?.let { income ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Income ${formatMoney(income)} · expenses " +
                        formatMoney(profile.monthlyExpenses),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
private fun ScoreGauge(score: Int, color: Color) {
    val animatedSweep by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f) * 270f,
        label = "riskScore",
    )
    val track = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)

    Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

            drawArc(
                color = track,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = 135f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${score}",
                style = MaterialTheme.typography.displayMedium,
                color = color,
            )
            Text(
                text = "out of 100",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
private fun ToleranceCard(profile: RiskProfile) {
    PennyCard {
        Text(
            text = "What makes up this score",
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            ToleranceCell(
                label = "Questionnaire",
                value = profile.toleranceScore,
                detail = profile.toleranceBand ?: "Not completed",
                modifier = Modifier.weight(1f),
            )
            ToleranceCell(
                label = "Spending behaviour",
                value = profile.behaviorScore,
                detail = "From your transactions",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Final score = 50% questionnaire + 50% spending behaviour.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ToleranceCell(
    label: String,
    value: Int?,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value?.let { "$it/100" } ?: "—",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ((value ?: 0) / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape),
            strokeCap = StrokeCap.Round,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LoanCard(profile: RiskProfile) {
    PennyCard {
        Text(
            text = "Loan eligibility estimate",
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(modifier = Modifier.height(10.dp))
        MetricRow(label = "Safe EMI", value = "${formatMoney(profile.safeEmiAmount)}/mo")
        PennyDivider()
        MetricRow(
            label = "Estimated principal",
            value = profile.maxLoanAmount?.let { formatMoney(it) } ?: "—",
        )
        PennyDivider()
        MetricRow(
            label = "Tenure",
            value = "${profile.maxLoanTenureMonths} months @ 10.5%",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Estimates use the 30% income rule; actual offers depend on lender policies.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun FactorRow(factor: RiskFactor) {
    val color = when (factor.impact) {
        "positive" -> PennyTheme.colors.income
        "negative" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = factor.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = factor.value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(text = factor.impact, color = color)
    }
}

@Composable
private fun bandColor(band: String): Color = when (band.lowercase()) {
    "aggressive" -> PennyTheme.colors.income
    "moderate" -> MaterialTheme.colorScheme.primary
    "conservative" -> PennyTheme.colors.warning
    else -> MaterialTheme.colorScheme.error
}
