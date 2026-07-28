package com.unifinanzas.mobile.data.remote

import com.unifinanzas.mobile.data.remote.dto.ContributionRequest
import com.unifinanzas.mobile.data.remote.dto.ContributionResponse
import com.unifinanzas.mobile.data.remote.dto.GoalRequest
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.data.remote.dto.TransactionRequest
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FinanceApi {
    @GET("finance/transactions")
    suspend fun listTransactions(): Response<List<TransactionResponse>>

    @POST("finance/transactions")
    suspend fun createTransaction(@Body request: TransactionRequest): Response<TransactionResponse>

    @PUT("finance/transactions/{id}")
    suspend fun updateTransaction(@Path("id") id: Long, @Body request: TransactionRequest): Response<TransactionResponse>

    @DELETE("finance/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Long): Response<Unit>

    @GET("finance/goals")
    suspend fun listGoals(): Response<List<GoalResponse>>

    @POST("finance/goals")
    suspend fun createGoal(@Body request: GoalRequest): Response<GoalResponse>

    @PUT("finance/goals/{id}")
    suspend fun updateGoal(@Path("id") id: Long, @Body request: GoalRequest): Response<GoalResponse>

    @PATCH("finance/goals/{id}/contribute")
    suspend fun contribute(@Path("id") id: Long, @Body request: ContributionRequest): Response<GoalResponse>

    @GET("finance/goals/{id}/contributions")
    suspend fun listContributions(@Path("id") id: Long): Response<List<ContributionResponse>>

    @DELETE("finance/goals/{id}")
    suspend fun deleteGoal(@Path("id") id: Long): Response<Unit>
}
