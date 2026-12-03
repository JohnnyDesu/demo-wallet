package com.hybrid.demowallet.data.remote.dto

data class TransactionDto(
    val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val type: String,
    val timestamp: Long
)
