package com.azevgabriel.finance.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.azevgabriel.finance.core.Account
import com.azevgabriel.finance.core.AccountRepository

private const val ACCOUNTS = "accounts"
private const val ACCOUNT_ID = "id"

@Composable
fun FinanceApp(repository: AccountRepository) {
    val navController = rememberNavController()
    NavHost(navController, startDestination = ACCOUNTS) {
        composable(ACCOUNTS) {
            AccountsScreen(
                viewModel = viewModel { AccountsViewModel(repository) },
                onAdd = { navController.navigate("$ACCOUNTS/${Account.NEW_ID}") },
                onOpen = { id -> navController.navigate("$ACCOUNTS/$id") },
            )
        }
        composable(
            route = "$ACCOUNTS/{$ACCOUNT_ID}",
            arguments = listOf(navArgument(ACCOUNT_ID) { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong(ACCOUNT_ID) ?: Account.NEW_ID
            EditAccountScreen(
                viewModel = viewModel { EditAccountViewModel(repository, id) },
                onClose = { navController.popBackStack(ACCOUNTS, inclusive = false) },
            )
        }
    }
}
