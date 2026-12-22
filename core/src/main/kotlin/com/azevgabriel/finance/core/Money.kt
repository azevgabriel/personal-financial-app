package com.azevgabriel.finance.core

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Keeps any realistic sum of balances far away from overflowing a Long. */
private const val MAX_DIGITS = 15

fun currencyOrNull(code: String): Currency? =
    try {
        Currency.getInstance(code.trim().uppercase(Locale.ROOT)).takeIf { it.defaultFractionDigits >= 0 }
    } catch (_: IllegalArgumentException) {
        null
    }

fun formatMoney(minor: Long, currency: Currency, locale: Locale): String =
    NumberFormat.getCurrencyInstance(locale).apply {
        this.currency = currency
        minimumFractionDigits = currency.defaultFractionDigits
        maximumFractionDigits = currency.defaultFractionDigits
    }.format(BigDecimal.valueOf(minor, currency.defaultFractionDigits))

/** The amount as a person would type it, without symbol or grouping: `1234,50`. */
fun formatAmountInput(minor: Long, currency: Currency, locale: Locale): String =
    BigDecimal.valueOf(minor, currency.defaultFractionDigits)
        .toPlainString()
        .replace('.', DecimalFormatSymbols.getInstance(locale).decimalSeparator)

/**
 * Reads an unsigned amount typed by a person and returns it in minor units, or null if it isn't valid.
 *
 * The locale decides what `1.234` means. A lone separator that can't be grouping, such as the
 * dot in `12.50` in Brazil, is read as the decimal separator.
 */
fun parseAmount(text: String, currency: Currency, locale: Locale): Long? {
    val input = text.filterNot { it.isWhitespace() || it == '\u00A0' || it == '\u202F' }
    if (input.none { it in '0'..'9' } || input.any { it !in '0'..'9' && it != '.' && it != ',' }) return null

    val localeDecimal = if (DecimalFormatSymbols.getInstance(locale).decimalSeparator == ',') ',' else '.'
    val localeGrouping = if (localeDecimal == ',') '.' else ','
    val loneGroupingIsDecimal = localeDecimal !in input &&
        input.count { it == localeGrouping } == 1 &&
        !isGrouped(input, localeGrouping)
    val decimal = if (loneGroupingIsDecimal) localeGrouping else localeDecimal
    val grouping = if (decimal == ',') '.' else ','

    if (input.count { it == decimal } > 1) return null
    val whole = input.substringBefore(decimal)
    val fraction = input.substringAfter(decimal, "")
    if (grouping in fraction || fraction.length > currency.defaultFractionDigits) return null
    if (grouping in whole && !isGrouped(whole, grouping)) return null

    val digits = whole.filter { it != grouping } + fraction.padEnd(currency.defaultFractionDigits, '0')
    return digits.trimStart('0').ifEmpty { "0" }.takeIf { it.length <= MAX_DIGITS }?.toLong()
}

private fun isGrouped(whole: String, grouping: Char): Boolean {
    val groups = whole.split(grouping)
    return groups.first().length in 1..3 && groups.drop(1).all { it.length == 3 }
}
