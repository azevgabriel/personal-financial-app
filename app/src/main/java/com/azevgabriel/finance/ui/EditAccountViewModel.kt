package com.azevgabriel.finance.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azevgabriel.finance.core.Account
import com.azevgabriel.finance.core.AccountRepository
import com.azevgabriel.finance.core.AccountType
import com.azevgabriel.finance.core.currencyOrNull
import com.azevgabriel.finance.core.formatAmountInput
import com.azevgabriel.finance.core.parseAmount
import java.util.Currency
import java.util.Locale
import kotlin.math.absoluteValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountForm(
    val isNew: Boolean,
    val name: String = "",
    val type: AccountType = AccountType.CHECKING,
    val currency: String,
    val amount: String = "",
    val owed: Boolean = false,
    val showErrors: Boolean = false,
    val busy: Boolean = false,
    val closed: Boolean = false,
)

class EditAccountViewModel(
    private val repository: AccountRepository,
    private val id: Long,
    private val locale: Locale = Locale.getDefault(),
) : ViewModel() {
    private val isNew = id == Account.NEW_ID
    private val _form = MutableStateFlow(
        AccountForm(isNew = isNew, currency = defaultCurrency(locale), busy = !isNew),
    )
    val form: StateFlow<AccountForm> = _form.asStateFlow()

    init {
        if (!isNew) viewModelScope.launch { load() }
    }

    fun edit(change: AccountForm.() -> AccountForm) {
        if (!_form.value.busy) _form.update(change)
    }

    fun isNameValid(form: AccountForm) = form.name.isNotBlank()

    fun isCurrencyValid(form: AccountForm) = currencyOrNull(form.currency) != null

    fun isAmountValid(form: AccountForm) = amountOf(form) != null

    fun save() {
        val form = _form.value
        if (form.busy) return
        val currency = currencyOrNull(form.currency)
        val amount = amountOf(form)
        if (!isNameValid(form) || currency == null || amount == null) {
            _form.update { it.copy(showErrors = true) }
            return
        }
        val account = Account(
            id = id,
            name = form.name.trim(),
            type = form.type,
            currency = currency.currencyCode,
            balanceMinor = if (form.owed) -amount else amount,
        )
        closeAfter { repository.save(account) }
    }

    fun delete() {
        if (!_form.value.busy) closeAfter { repository.delete(id) }
    }

    private suspend fun load() {
        val account = repository.find(id)
        if (account == null) {
            _form.update { it.copy(closed = true) }
            return
        }
        _form.value = AccountForm(
            isNew = false,
            name = account.name,
            type = account.type,
            currency = account.currency,
            amount = formatAmountInput(
                account.balanceMinor.absoluteValue,
                Currency.getInstance(account.currency),
                locale,
            ),
            owed = account.balanceMinor < 0,
        )
    }

    /** An empty amount is a zero balance. A bad currency is reported on its own field, not here. */
    private fun amountOf(form: AccountForm): Long? {
        val currency = currencyOrNull(form.currency) ?: Currency.getInstance(FALLBACK_CURRENCY)
        return if (form.amount.isBlank()) 0L else parseAmount(form.amount, currency, locale)
    }

    private fun closeAfter(action: suspend () -> Unit) {
        _form.update { it.copy(busy = true) }
        viewModelScope.launch {
            action()
            _form.update { it.copy(closed = true) }
        }
    }
}

private const val FALLBACK_CURRENCY = "USD"

private fun defaultCurrency(locale: Locale): String =
    try {
        Currency.getInstance(locale)?.currencyCode
    } catch (_: IllegalArgumentException) {
        null
    } ?: FALLBACK_CURRENCY
