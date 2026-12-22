package com.azevgabriel.finance.core

import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAll(): Flow<List<Account>>

    suspend fun find(id: Long): Account?

    /** Inserts the account when its id is [Account.NEW_ID], otherwise updates it. */
    suspend fun save(account: Account)

    suspend fun delete(id: Long)
}
