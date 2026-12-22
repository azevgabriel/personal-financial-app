package com.azevgabriel.finance.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azevgabriel.finance.core.Account
import com.azevgabriel.finance.core.AccountRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AccountsViewModel(repository: AccountRepository) : ViewModel() {
    /** Null until the accounts have been read for the first time. */
    val accounts: StateFlow<List<Account>?> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
