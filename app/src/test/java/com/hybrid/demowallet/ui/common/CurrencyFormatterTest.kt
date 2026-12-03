package com.hybrid.demowallet.ui.common

import com.hybrid.demowallet.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CurrencyFormatterTest {

    @Test
    fun `formats balances accurately across USD, EUR, and SGD`() {
        assertEquals("$12,450.00", CurrencyFormatter.formatBalance(BigDecimal("12450.00"), "USD"))
        assertEquals("€4,820.00", CurrencyFormatter.formatBalance(BigDecimal("4820.00"), "EUR"))
        assertEquals("S$8,250.00", CurrencyFormatter.formatBalance(BigDecimal("8250.00"), "SGD"))
    }

    @Test
    fun `formats signed deposit and payment amounts cleanly`() {
        assertEquals(
            "+$500.00",
            CurrencyFormatter.formatSignedAmount(BigDecimal("500.00"), "USD", TransactionType.DEPOSIT)
        )
        assertEquals(
            "-$120.00",
            CurrencyFormatter.formatSignedAmount(BigDecimal("120.00"), "USD", TransactionType.PAYMENT)
        )
    }
}
