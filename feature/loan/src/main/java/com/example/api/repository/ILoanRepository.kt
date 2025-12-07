package com.example.api.repository


import com.example.api.model.LoanModel


interface ILoanRepository {
    suspend fun sendApply(amount: Int, period: Int, totalRepayment: Int): LoanModel

    fun loadTheme(): Int

    fun getLastAmount(): Float

    fun getLastDuration(): Int

    fun saveAmount(amount: Float)

    fun saveDuration(duration: Int)

    fun saveTheme(theme: Int)

    fun getLastSelection(): Pair<Float, Int>?
}