package com.example.loancalculator.di

import com.example.api.presentation.LoanViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val storeModule = module {
    viewModelOf(::LoanViewModel)
}