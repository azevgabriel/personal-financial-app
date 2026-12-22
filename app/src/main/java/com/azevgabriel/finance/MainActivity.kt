package com.azevgabriel.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.azevgabriel.finance.ui.FinanceApp
import com.azevgabriel.finance.ui.FinanceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as FinanceApplication).accountRepository
        setContent {
            FinanceTheme { FinanceApp(repository) }
        }
    }
}
