package com.azevgabriel.finance.data

import com.azevgabriel.finance.core.Account
import com.azevgabriel.finance.core.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAccountRepository(private val dao: AccountDao) : AccountRepository {
    override fun observeAll(): Flow<List<Account>> =
        dao.observeAll().map { rows -> rows.map(AccountEntity::toAccount) }

    override suspend fun find(id: Long): Account? = dao.find(id)?.toAccount()

    override suspend fun save(account: Account) = dao.upsert(account.toEntity())

    override suspend fun delete(id: Long) = dao.delete(id)
}

private fun AccountEntity.toAccount() = Account(id, name, type, currency, balanceMinor)

private fun Account.toEntity() = AccountEntity(id, name, type, currency, balanceMinor)
