package com.azevgabriel.finance

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.azevgabriel.finance.core.AccountRepository
import com.azevgabriel.finance.data.AppDatabase
import com.azevgabriel.finance.data.RoomAccountRepository

class FinanceApplication : Application() {
    val accountRepository: AccountRepository by lazy {
        val database = Room.databaseBuilder<AppDatabase>(this, "finance.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
        RoomAccountRepository(database.accountDao())
    }
}
