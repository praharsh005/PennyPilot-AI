package com.pennypilot.app.data.repository

import com.pennypilot.app.data.remote.ApiErrorMapper
import com.pennypilot.app.data.remote.PennyPilotApi
import com.pennypilot.app.data.remote.dto.WhatIfRequestDto
import com.pennypilot.app.data.remote.toDomain
import com.pennypilot.app.domain.model.Recommendation
import com.pennypilot.app.domain.model.WhatIfResult
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

interface RecommendationRepository {
    suspend fun fetchRecommendation(): Recommendation
    suspend fun simulate(category: String, monthlyReduction: Double): WhatIfResult
}

@Singleton
class RecommendationRepositoryImpl @Inject constructor(
    private val api: PennyPilotApi,
) : RecommendationRepository {

    override suspend fun fetchRecommendation(): Recommendation = mapNetwork {
        api.getRecommendations().toDomain()
    }

    override suspend fun simulate(category: String, monthlyReduction: Double): WhatIfResult = mapNetwork {
        api.postWhatIf(WhatIfRequestDto(category = category, monthlyReduction = monthlyReduction)).toDomain()
    }

    private suspend fun <T> mapNetwork(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        throw ApiErrorMapper.map(t)
    }
}