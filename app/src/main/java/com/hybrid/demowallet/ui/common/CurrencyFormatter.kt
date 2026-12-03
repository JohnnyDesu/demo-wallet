package com.hybrid.demowallet.ui.common

import com.hybrid.demowallet.domain.model.TransactionType
import java.math.BigDecimal
import java.text.DecimalFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {

    private val numberFormat = DecimalFormat("#,##0.00")

    fun formatBalance(amount: BigDecimal, currencyCode: String): String {
        val symbol = symbolFor(currencyCode)
        val absFormatted = numberFormat.format(amount.abs())
        return if (amount.signum() < 0) "-$symbol$absFormatted" else "$symbol$absFormatted"
    }

    fun formatSignedAmount(
        amount: BigDecimal,
        currencyCode: String,
        type: TransactionType
    ): String {
        val sign = when (type) {
            TransactionType.DEPOSIT -> "+"
            TransactionType.PAYMENT -> "-"
        }
        return "$sign${symbolFor(currencyCode)}${numberFormat.format(amount.abs())}"
    }

    private fun symbolFor(currencyCode: String): String = when (currencyCode.uppercase(Locale.US)) {
        "USD" -> "$"
        "EUR" -> "€"
        "SGD" -> "S$"
        else -> runCatching { Currency.getInstance(currencyCode).symbol }
            .getOrDefault("$currencyCode ")
    }
}
