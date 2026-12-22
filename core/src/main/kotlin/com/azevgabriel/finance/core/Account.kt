package com.azevgabriel.finance.core

enum class AccountType { CHECKING, SAVINGS, CASH, CREDIT_CARD, INVESTMENT }

/**
 * A place where money is kept or owed. A negative balance is money owed.
 *
 * [balanceMinor] is in the smallest unit of [currency] (cents for BRL or USD), because
 * floating point numbers can't represent money exactly.
 */
data class Account(
    val id: Long = NEW_ID,
    val name: String,
    val type: AccountType,
    val currency: String,
    val balanceMinor: Long,
) {
    companion object {
        const val NEW_ID = 0L
    }
}

/** Sums balances per currency, ordered by currency code. Different currencies are never added together. */
fun List<Account>.totalsByCurrency(): Map<String, Long> =
    groupBy(Account::currency)
        .mapValues { (_, accounts) -> accounts.sumOf(Account::balanceMinor) }
        .toSortedMap()
