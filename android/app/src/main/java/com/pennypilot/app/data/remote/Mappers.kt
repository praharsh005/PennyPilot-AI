package com.pennypilot.app.data.remote

import com.pennypilot.app.data.local.StatementEntity
import com.pennypilot.app.data.local.TransactionEntity
import com.pennypilot.app.data.remote.dto.AllocationItemDto
import com.pennypilot.app.data.remote.dto.BreakdownItemDto
import com.pennypilot.app.data.remote.dto.BudgetDto
import com.pennypilot.app.data.remote.dto.CategoryAmountDto
import com.pennypilot.app.data.remote.dto.ChatResponseDto
import com.pennypilot.app.data.remote.dto.InsightsSummaryDto
import com.pennypilot.app.data.remote.dto.MarketQuoteDto
import com.pennypilot.app.data.remote.dto.MonthTrendDto
import com.pennypilot.app.data.remote.dto.RecommendationContextDto
import com.pennypilot.app.data.remote.dto.RecommendationDto
import com.pennypilot.app.data.remote.dto.RecommendationNoteDto
import com.pennypilot.app.data.remote.dto.RecurringItemDto
import com.pennypilot.app.data.remote.dto.RiskFactorDto
import com.pennypilot.app.data.remote.dto.RiskProfileDto
import com.pennypilot.app.data.remote.dto.RiskQuestionDto
import com.pennypilot.app.data.remote.dto.StatementItemDto
import com.pennypilot.app.data.remote.dto.StatementUploadResponseDto
import com.pennypilot.app.data.remote.dto.TokenResponseDto
import com.pennypilot.app.data.remote.dto.TransactionDto
import com.pennypilot.app.data.remote.dto.TransactionPageDto
import com.pennypilot.app.data.remote.dto.UserDto
import com.pennypilot.app.data.remote.dto.WhatIfBlockDto
import com.pennypilot.app.data.remote.dto.WhatIfImpactDto
import com.pennypilot.app.data.remote.dto.WhatIfResultDto
import com.pennypilot.app.domain.model.AllocationItem
import com.pennypilot.app.domain.model.AssistantReply
import com.pennypilot.app.domain.model.AuthTokens
import com.pennypilot.app.domain.model.Budget
import com.pennypilot.app.domain.model.CategoryAmount
import com.pennypilot.app.domain.model.CategoryBreakdownItem
import com.pennypilot.app.domain.model.InsightsSummary
import com.pennypilot.app.domain.model.MarketQuote
import com.pennypilot.app.domain.model.MonthTrend
import com.pennypilot.app.domain.model.Recommendation
import com.pennypilot.app.domain.model.RecommendationContext
import com.pennypilot.app.domain.model.RecommendationNote
import com.pennypilot.app.domain.model.RecurringItem
import com.pennypilot.app.domain.model.RiskFactor
import com.pennypilot.app.domain.model.RiskProfile
import com.pennypilot.app.domain.model.RiskQuestion
import com.pennypilot.app.domain.model.RiskQuestionOption
import com.pennypilot.app.domain.model.StatementInfo
import com.pennypilot.app.domain.model.StatementUploadResult
import com.pennypilot.app.domain.model.Transaction
import com.pennypilot.app.domain.model.TransactionPage
import com.pennypilot.app.domain.model.User
import com.pennypilot.app.domain.model.WhatIfBlock
import com.pennypilot.app.domain.model.WhatIfImpact
import com.pennypilot.app.domain.model.WhatIfResult

fun TokenResponseDto.toDomain() = AuthTokens(
    accessToken = accessToken,
    refreshToken = refreshToken,
    tokenType = tokenType,
)

fun UserDto.toDomain() = User(
    id = id,
    email = email,
    fullName = fullName,
    isActive = isActive,
    createdAt = createdAt,
)

fun TransactionDto.toDomain() = Transaction(
    id = id,
    statementId = statementId,
    date = date,
    description = description,
    amount = amount,
    transactionType = transactionType,
    balance = balance,
    category = category,
    confidence = confidence,
    isRecurring = isRecurring,
)

fun TransactionDto.toEntity() = TransactionEntity(
    id = id,
    statementId = statementId,
    date = date,
    description = description,
    amount = amount,
    transactionType = transactionType,
    balance = balance,
    category = category,
    confidence = confidence,
    isRecurring = isRecurring,
)

fun TransactionPageDto.toDomain() = TransactionPage(
    items = items.map { it.toDomain() },
    total = total,
    page = page,
    pageSize = pageSize,
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    statementId = statementId,
    date = date,
    description = description,
    amount = amount,
    transactionType = transactionType,
    balance = balance,
    category = category,
    confidence = confidence,
    isRecurring = isRecurring,
)

fun StatementUploadResponseDto.toDomain() = StatementUploadResult(
    id = id,
    filename = filename,
    bankName = bankName,
    parseStatus = parseStatus,
    transactionCount = transactionCount,
    transactions = transactions.map { it.toDomain() },
)

fun StatementUploadResponseDto.toStatementEntity() = StatementEntity(
    id = id,
    filename = filename,
    fileType = fileType,
    bankName = bankName,
    periodStart = periodStart,
    periodEnd = periodEnd,
    parseStatus = parseStatus,
    transactionCount = transactionCount,
    createdAt = java.time.LocalDateTime.now().toString(),
)

fun StatementItemDto.toDomain() = StatementInfo(
    id = id,
    filename = filename,
    fileType = fileType,
    bankName = bankName,
    periodStart = periodStart,
    periodEnd = periodEnd,
    parseStatus = parseStatus,
    transactionCount = transactionCount,
    errorMessage = errorMessage,
    createdAt = createdAt,
)

fun StatementItemDto.toStatementEntity() = StatementEntity(
    id = id,
    filename = filename,
    fileType = fileType,
    bankName = bankName,
    periodStart = periodStart,
    periodEnd = periodEnd,
    parseStatus = parseStatus,
    transactionCount = transactionCount,
    createdAt = createdAt,
)

fun StatementEntity.toStatementInfo() = StatementInfo(
    id = id,
    filename = filename,
    fileType = fileType,
    bankName = bankName,
    periodStart = periodStart,
    periodEnd = periodEnd,
    parseStatus = parseStatus,
    transactionCount = transactionCount,
    errorMessage = null,
    createdAt = createdAt,
)

fun BudgetDto.toDomain() = Budget(
    category = category,
    monthlyLimit = monthlyLimit,
    spent = spent,
    percentage = percentage,
    overrun = overrun,
)

fun CategoryAmountDto.toDomain() = CategoryAmount(
    category = category,
    amount = amount,
    percentage = percentage,
)

fun InsightsSummaryDto.toDomain() = InsightsSummary(
    month = month,
    income = income,
    expenses = expenses,
    savings = savings,
    savingsRate = savingsRate,
    transactionCount = transactionCount,
    topCategories = topCategories.map { it.toDomain() },
)

fun MonthTrendDto.toDomain() = MonthTrend(
    month = month,
    income = income,
    expenses = expenses,
    savings = savings,
)

fun BreakdownItemDto.toDomain() = CategoryBreakdownItem(
    category = category,
    amount = amount,
    percentage = percentage,
    transactionCount = transactionCount,
)

fun RecurringItemDto.toDomain() = RecurringItem(
    transactionId = transactionId,
    description = description,
    amount = amount,
    category = category,
    kind = kind,
    intervalDays = intervalDays,
    occurrences = occurrences,
    confidence = confidence,
    firstDate = firstDate,
    lastDate = lastDate,
    nextExpectedDate = nextExpectedDate,
)

fun RiskFactorDto.toDomain() = RiskFactor(
    name = name,
    value = value,
    impact = impact,
)

fun RiskProfileDto.toDomain() = RiskProfile(
    score = score,
    band = band,
    summary = summary,
    factors = factors.map { it.toDomain() },
    income = income,
    monthlyExpenses = monthlyExpenses,
    savingsRate = savingsRate,
    emiLoadRatio = emiLoadRatio,
    safeEmiAmount = safeEmiAmount,
    maxLoanAmount = maxLoanAmount,
    maxLoanTenureMonths = maxLoanTenureMonths,
    toleranceScore = toleranceScore,
    toleranceBand = toleranceBand,
    behaviorScore = behaviorScore ?: 0,
    questionnaireCompleted = questionnaireCompleted == true,
)

fun RiskQuestionDto.toDomain() = RiskQuestion(
    id = id,
    text = text,
    options = options.map { RiskQuestionOption(id = it.id, label = it.label) },
)

fun AllocationItemDto.toDomain() = AllocationItem(
    assetClass = assetClass,
    label = label,
    percentage = percentage,
    rationale = rationale,
)

fun MarketQuoteDto.toDomain() = MarketQuote(
    symbol = symbol,
    name = name,
    price = price,
    changePct = changePct,
    asOf = asOf,
    source = source,
    status = status,
)

fun RecommendationContextDto.toDomain() = RecommendationContext(
    monthsUsed = monthsUsed,
    monthlyIncome = monthlyIncome,
    monthlyExpenses = monthlyExpenses,
    savingsRate = savingsRate,
    investableMonthly = investableMonthly,
)

fun RecommendationNoteDto.toDomain() = RecommendationNote(
    kind = kind,
    text = text,
)

fun RecommendationDto.toDomain() = Recommendation(
    status = status,
    riskScore = riskScore,
    riskBand = riskBand,
    toleranceScore = toleranceScore,
    behaviorScore = behaviorScore,
    insufficientReason = insufficientReason,
    context = context?.toDomain(),
    allocation = allocation.map { it.toDomain() },
    allocationSummary = allocationSummary,
    notes = notes.map { it.toDomain() },
    market = market.map { it.toDomain() },
    educationalDisclaimer = educationalDisclaimer,
)

fun ChatResponseDto.toDomain() = AssistantReply(
    answer = answer,
    disclaimer = disclaimer,
)

fun WhatIfBlockDto.toDomain() = WhatIfBlock(
    monthlyExpenses = monthlyExpenses,
    monthlySavings = monthlySavings,
    savingsRate = savingsRate,
)

fun WhatIfImpactDto.toDomain() = WhatIfImpact(
    monthlyExpenseReduction = monthlyExpenseReduction,
    additionalMonthlyInvestable = additionalMonthlyInvestable,
    annualisedExtraInvestable = annualisedExtraInvestable,
)

fun WhatIfResultDto.toDomain() = WhatIfResult(
    category = category,
    monthlyReduction = monthlyReduction,
    monthsUsed = monthsUsed,
    currentMonthlySpend = currentMonthlySpend,
    monthlyIncome = monthlyIncome,
    original = original.toDomain(),
    simulated = simulated.toDomain(),
    impact = impact.toDomain(),
    narrative = narrative,
    isSimulation = isSimulation,
    educationalDisclaimer = educationalDisclaimer,
)
