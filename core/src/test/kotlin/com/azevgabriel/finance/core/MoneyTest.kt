package com.azevgabriel.finance.core

import java.util.Currency
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    private val brazil = Locale.forLanguageTag("pt-BR")
    private val brl = Currency.getInstance("BRL")
    private val usd = Currency.getInstance("USD")
    private val jpy = Currency.getInstance("JPY")

    @Test
    fun `reads amounts in the Brazilian format`() {
        assertEquals(123_450L, parseAmount("1.234,50", brl, brazil))
        assertEquals(123_400L, parseAmount("1.234", brl, brazil))
        assertEquals(1_250L, parseAmount("12,5", brl, brazil))
        assertEquals(1_250L, parseAmount("12.50", brl, brazil))
    }

    @Test
    fun `reads amounts in the US format`() {
        assertEquals(123_450L, parseAmount("1,234.50", usd, Locale.US))
        assertEquals(50L, parseAmount(".50", usd, Locale.US))
        assertEquals(1_250L, parseAmount("12,50", usd, Locale.US))
        assertEquals(0L, parseAmount("0", usd, Locale.US))
    }

    @Test
    fun `respects the number of decimals of the currency`() {
        assertEquals(1_234L, parseAmount("1,234", jpy, Locale.US))
        assertNull(parseAmount("12.5", jpy, Locale.US))
        assertNull(parseAmount("1.234", usd, Locale.US))
    }

    @Test
    fun `rejects text that is not an amount`() {
        listOf("", ".", "abc", "-5", "1.2.3", "1,23,4", "1,234.5,6", "9999999999999999").forEach {
            assertNull(it, parseAmount(it, usd, Locale.US))
        }
    }

    @Test
    fun `typed form of an amount reads back as the same amount`() {
        listOf(0L, 5L, 123_450L, 99_999_999L).forEach {
            assertEquals(it, parseAmount(formatAmountInput(it, brl, brazil), brl, brazil))
        }
        assertEquals(500L, parseAmount(formatAmountInput(500, jpy, brazil), jpy, brazil))
    }

    @Test
    fun `formats with the symbol of the currency`() {
        assertEquals("$1,234.50", formatMoney(123_450, usd, Locale.US))
        assertEquals("R$ 1.234,50", formatMoney(123_450, brl, brazil).replace('\u00A0', ' '))
        assertEquals("¥500", formatMoney(500, jpy, Locale.US))
    }

    @Test
    fun `accepts only real currency codes`() {
        assertNotNull(currencyOrNull(" brl "))
        assertNull(currencyOrNull("ZZZ"))
        assertNull(currencyOrNull(""))
        assertNull(currencyOrNull("XAU"))
    }
}
