package com.unifinanzas.mobile.data.repository

import com.unifinanzas.mobile.data.remote.FinanceApi
import com.unifinanzas.mobile.data.remote.dto.ContributionRequest
import com.unifinanzas.mobile.data.remote.dto.ContributionResponse
import com.unifinanzas.mobile.data.remote.dto.GoalRequest
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.util.ApiResult
import com.unifinanzas.mobile.util.safeCall

class GoalRepository(private val api: FinanceApi) {
    suspend fun list(): ApiResult<List<GoalResponse>> = safeCall { api.listGoals() }
    suspend fun create(request: GoalRequest): ApiResult<GoalResponse> = safeCall { api.createGoal(request) }
    suspend fun update(id: Long, request: GoalRequest): ApiResult<GoalResponse> = safeCall { api.updateGoal(id, request) }
    suspend fun contribute(id: Long, request: ContributionRequest): ApiResult<GoalResponse> = safeCall { api.contribute(id, request) }
    suspend fun listContributions(id: Long): ApiResult<List<ContributionResponse>> = safeCall { api.listContributions(id) }
    suspend fun delete(id: Long): ApiResult<Unit> = safeCall { api.deleteGoal(id) }
}
