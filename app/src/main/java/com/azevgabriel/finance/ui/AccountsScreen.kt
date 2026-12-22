package com.azevgabriel.finance.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azevgabriel.finance.R
import com.azevgabriel.finance.core.Account
import com.azevgabriel.finance.core.AccountType
import com.azevgabriel.finance.core.formatMoney
import com.azevgabriel.finance.core.totalsByCurrency
import java.util.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(viewModel: AccountsViewModel, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.accounts_title)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                // The button hides its text from screen readers, so the icon carries the label.
                icon = { Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_account)) },
                text = { Text(stringResource(R.string.add_account)) },
            )
        },
    ) { padding ->
        val loaded = accounts
        when {
            loaded == null -> Unit
            loaded.isEmpty() -> EmptyAccounts(Modifier.padding(padding))
            else -> AccountList(loaded, onOpen, Modifier.padding(padding))
        }
    }
}

@Composable
private fun EmptyAccounts(modifier: Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            stringResource(R.string.accounts_empty),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AccountList(accounts: List<Account>, onOpen: (Long) -> Unit, modifier: Modifier) {
    // The bottom space lets the last account scroll clear of the button.
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
        item(key = "totals") { Totals(accounts.totalsByCurrency()) }
        items(accounts, key = Account::id) { account ->
            ListItem(
                supportingContent = { Text(stringResource(account.type.label)) },
                trailingContent = {
                    Text(
                        moneyText(account.balanceMinor, account.currency),
                        style = MaterialTheme.typography.titleMedium,
                        color = balanceColor(account.balanceMinor),
                    )
                },
                modifier = Modifier.clickable { onOpen(account.id) },
            ) { Text(account.name) }
        }
    }
}

@Composable
private fun Totals(totals: Map<String, Long>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.total_balance), style = MaterialTheme.typography.labelLarge)
            totals.forEach { (currency, minor) ->
                Text(moneyText(minor, currency), style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@Composable
private fun balanceColor(minor: Long) =
    if (minor < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

@Composable
private fun moneyText(minor: Long, currency: String): String =
    formatMoney(minor, Currency.getInstance(currency), LocalConfiguration.current.locales[0])

@get:StringRes
val AccountType.label: Int
    get() = when (this) {
        AccountType.CHECKING -> R.string.type_checking
        AccountType.SAVINGS -> R.string.type_savings
        AccountType.CASH -> R.string.type_cash
        AccountType.CREDIT_CARD -> R.string.type_credit_card
        AccountType.INVESTMENT -> R.string.type_investment
    }
