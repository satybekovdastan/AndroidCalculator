package com.example.loancalculator.di

import com.example.api.screens.MainViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureModule = module {
    viewModel { MainViewModel() }
}