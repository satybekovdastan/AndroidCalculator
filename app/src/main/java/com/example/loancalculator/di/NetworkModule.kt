package com.example.loancalculator.di

import com.das.network.ConverterFactoryDiNames
import com.das.network.NetworkDiNames
import com.das.network.ServiceGenerator
import org.koin.core.qualifier.named
import org.koin.dsl.module
import com.das.api.services.LoanApi

private const val baseUrl = "https://jsonplaceholder.typicode.com/"

val networkModule = module {
    single {
        ServiceGenerator.generate<LoanApi>(
            baseUrl,
            get(named(ConverterFactoryDiNames.GSON)),
            get(named(NetworkDiNames.LIST_INTERCEPTOR))
        )
    }

}