package com.example.api.repository

import com.example.api.model.LoanModel
import com.example.api.model.toModel
import com.das.api.requests.LoanApplicationRequest
import com.das.api.services.LoanApi
import com.example.cache.CacheDataStore
import com.example.cache.ThemeInteractor


class LoanRepository(
    private val api: LoanApi,
    private val cacheDataStore: CacheDataStore,
    private val themeInteractor: ThemeInteractor
) :  ILoanRepository {

    override suspend fun sendApply(
        amount: Int,
        period: Int,
        totalRepayment: Int
    ): LoanModel {
        val loanRequest = LoanApplicationRequest(
            amount,
            period,
            totalRepayment
        )

        val model = api.apply(loanRequest).toModel()
        return model
    }

    override fun loadTheme(): Int {
        return cacheDataStore.loadTheme()
    }

    override fun getLastAmount(): Float {
       return cacheDataStore.getAmount()
    }

    override fun getLastDuration(): Int {
       return cacheDataStore.getDuration()
    }

    override fun saveAmount(amount: Float) {
        cacheDataStore.saveAmount(amount)
    }

    override fun saveDuration(duration: Int) {
        cacheDataStore.saveDuration(duration)
    }

    override fun saveTheme(theme: Int) {
        themeInteractor.setTheme(theme)
    }

    override fun getLastSelection(): Pair<Float, Int>? {
        val amount = cacheDataStore.getAmount()
        val days = cacheDataStore.getDuration()
        return if (amount != -1f && days != -1) amount to days else null
    }
}
