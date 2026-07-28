package com.unifinanzas.mobile.data.repository

import com.unifinanzas.mobile.data.remote.FinanceApi
import com.unifinanzas.mobile.data.remote.dto.TransactionRequest
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.util.ApiResult
import com.unifinanzas.mobile.util.safeCall

class TransactionRepository(private val api: FinanceApi) {
    suspend fun list(): ApiResult<List<TransactionResponse>> = safeCall { api.listTransactions() }
    suspend fun create(request: TransactionRequest): ApiResult<TransactionResponse> = safeCall { api.createTransaction(request) }
    suspend fun update(id: Long, request: TransactionRequest): ApiResult<TransactionResponse> = safeCall { api.updateTransaction(id, request) }
    suspend fun delete(id: Long): ApiResult<Unit> = safeCall { api.deleteTransaction(id) }
}
