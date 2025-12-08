package com.example.api.repository


import com.example.api.model.LoanModel


interface ILoanRepository {
    suspend fun sendApply(amount: Int, period: Int, totalRepayment: Int): LoanModel

    suspend fun loadTheme(): Int

    suspend fun getLastAmount(): Float

    suspend fun getLastDuration(): Int

    suspend fun saveAmount(amount: Float)

    suspend fun saveDuration(duration: Int)

    suspend fun saveTheme(theme: Int)

    suspend fun getLastSelection(): Pair<Float, Int>?
}