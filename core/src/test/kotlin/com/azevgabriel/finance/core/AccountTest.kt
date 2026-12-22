package com.azevgabriel.finance.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AccountTest {
    private fun account(currency: String, balance: Long) =
        Account(name = "x", type = AccountType.CHECKING, currency = currency, balanceMinor = balance)

    @Test
    fun `totals subtract what is owed and keep currencies apart`() {
        val accounts = listOf(account("USD", 500), account("BRL", 10_000), account("BRL", -2_500))
        assertEquals(listOf("BRL" to 7_500L, "USD" to 500L), accounts.totalsByCurrency().toList())
    }

    @Test
    fun `no accounts means no totals`() {
        assertEquals(emptyMap<String, Long>(), emptyList<Account>().totalsByCurrency())
    }
}
