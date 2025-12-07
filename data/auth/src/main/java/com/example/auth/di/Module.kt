package com.example.auth.di

import com.example.auth.AuthRepository
import com.example.auth.impl.AuthRepositoryImpl
import org.koin.dsl.module

val authRepositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get()) }
}