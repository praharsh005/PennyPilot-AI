package com.pennypilot.app.data.repository

import com.pennypilot.app.data.remote.ApiErrorMapper
import com.pennypilot.app.data.remote.PennyPilotApi
import com.pennypilot.app.data.remote.dto.RiskQuestionnaireSubmitDto
import com.pennypilot.app.data.remote.toDomain
import com.pennypilot.app.domain.model.ApiException
import com.pennypilot.app.domain.model.CategoryBreakdownItem
import com.pennypilot.app.domain.model.InsightsSummary
import com.pennypilot.app.domain.model.MonthTrend
import com.pennypilot.app.domain.model.RecurringItem
import com.pennypilot.app.domain.model.RiskProfile
import com.pennypilot.app.domain.model.RiskQuestion
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

interface InsightsRepository {
    suspend fun fetchCategories(): List<String>
    suspend fun fetchSummary(month: String?): InsightsSummary
    suspend fun fetchMonthlyTrends(months: Int): List<MonthTrend>
    suspend fun fetchCategoryBreakdown(month: String?): List<CategoryBreakdownItem>
    suspend fun fetchRecurring(): List<RecurringItem>
    suspend fun fetchRiskProfile(): RiskProfile
    suspend fun fetchRiskQuestions(): List<RiskQuestion>
    suspend fun submitRiskQuestionnaire(answers: Map<String, String>): RiskProfile
}

@Singleton
class InsightsRepositoryImpl @Inject constructor(
    private val api: PennyPilotApi,
) : InsightsRepository {

    override suspend fun fetchCategories(): List<String> = mapNetwork {
        api.getCategories().categories
    }

    override suspend fun fetchSummary(month: String?): InsightsSummary = mapNetwork {
        api.getInsightsSummary(month).toDomain()
    }

    override suspend fun fetchMonthlyTrends(months: Int): List<MonthTrend> = mapNetwork {
        api.getMonthlyTrends(months).months.map { it.toDomain() }
    }

    override suspend fun fetchCategoryBreakdown(month: String?): List<CategoryBreakdownItem> = mapNetwork {
        api.getCategoryBreakdown(month).categories.map { it.toDomain() }
    }

    override suspend fun fetchRecurring(): List<RecurringItem> = mapNetwork {
        api.getRecurring().items.map { it.toDomain() }
    }

    override suspend fun fetchRiskProfile(): RiskProfile = mapNetwork {
        api.getRiskProfile().toDomain()
    }

    override suspend fun fetchRiskQuestions(): List<RiskQuestion> = mapNetwork {
        api.getRiskQuestions().questions.map { it.toDomain() }
    }

    override suspend fun submitRiskQuestionnaire(answers: Map<String, String>): RiskProfile = mapNetwork {
        api.submitRiskQuestionnaire(RiskQuestionnaireSubmitDto(answers = answers)).assessment.toDomain()
    }

    private suspend fun <T> mapNetwork(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        throw ApiErrorMapper.map(t)
    }
}
