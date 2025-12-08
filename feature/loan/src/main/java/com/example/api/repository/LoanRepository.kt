package com.example.api.repository

import com.example.api.model.LoanModel
import com.example.api.model.toModel
import com.das.api.requests.LoanApplicationRequest
import com.das.api.services.LoanApi
import com.das.network.dispatchers.AppDispatchers
import com.example.cache.CacheDataStore
import com.example.cache.ThemeInteractor
import kotlinx.coroutines.withContext


class LoanRepository(
    private val api: LoanApi,
    private val cacheDataStore: CacheDataStore,
    private val themeInteractor: ThemeInteractor,
    private val coroutineDispatcher: AppDispatchers
) :  ILoanRepository {

    override suspend fun sendApply(
        amount: Int,
        period: Int,
        totalRepayment: Int
    ) = withContext(coroutineDispatcher.io) {
        val loanRequest = LoanApplicationRequest(
            amount,
            period,
            totalRepayment
        )

        api.apply(loanRequest).toModel()
    }

    override suspend fun loadTheme() = withContext(coroutineDispatcher.io) {
        cacheDataStore.loadTheme()
    }

    override suspend fun getLastAmount() = withContext(coroutineDispatcher.io)  {
        cacheDataStore.getAmount()
    }

    override suspend fun getLastDuration() = withContext(coroutineDispatcher.io)  {
        cacheDataStore.getDuration()
    }

    override suspend fun saveAmount(amount: Float) {
        cacheDataStore.saveAmount(amount)
    }

    override suspend fun saveDuration(duration: Int) {
        cacheDataStore.saveDuration(duration)
    }

    override suspend fun saveTheme(theme: Int) {
        themeInteractor.setTheme(theme)
    }

    override suspend fun getLastSelection() = withContext(coroutineDispatcher.io) {
        val amount = cacheDataStore.getAmount()
        val days = cacheDataStore.getDuration()
        if (amount != -1f && days != -1) amount to days else null
    }
}
