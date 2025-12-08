package com.example.loancalculator.di

import com.example.api.repository.LoanRepository
import com.example.api.repository.ILoanRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<ILoanRepository> { LoanRepository(get(), get(), get(), get()) }
}