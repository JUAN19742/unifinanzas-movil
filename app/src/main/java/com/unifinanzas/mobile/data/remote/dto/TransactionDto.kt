package com.unifinanzas.mobile.data.remote.dto

import java.math.BigDecimal

data class TransactionRequest(
    val category: String,
    val type: String,
    val amount: BigDecimal,
    val date: String,
    val description: String?
)

data class TransactionResponse(
    val id: Long,
    val category: String,
    val type: String,
    val amount: BigDecimal,
    val date: String,
    val description: String?
)
