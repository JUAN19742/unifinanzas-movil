package com.unifinanzas.mobile.data.remote.dto

import java.math.BigDecimal

data class ContributionRequest(
    val transactionId: Long,
    val amount: BigDecimal
)

data class ContributionResponse(
    val id: Long,
    val goalId: Long,
    val transactionId: Long,
    val amount: BigDecimal,
    val contributedAt: String
)
