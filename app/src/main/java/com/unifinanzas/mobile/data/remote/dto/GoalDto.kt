package com.unifinanzas.mobile.data.remote.dto

import java.math.BigDecimal

data class GoalRequest(
    val name: String,
    val goalType: String,
    val targetAmount: BigDecimal,
    val targetDate: String
)

data class GoalResponse(
    val id: Long,
    val name: String,
    val goalType: String,
    val targetAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val targetDate: String,
    val status: String
)
