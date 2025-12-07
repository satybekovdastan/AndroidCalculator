package com.example.loancalculator.common

import com.example.cache.CacheDataStore
import android.content.SharedPreferences
import com.example.cache.Cache
import com.example.cache.ThemeInteractor
import com.example.loancalculator.application.APP_SCOPE
import com.example.loancalculator.application.AppScope
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module
import com.example.loancalculator.common.dispatchers.AppDispatchers
import com.das.api.interceptor.NetworkConfiguration

private const val SHARED_PREFERENCES_KEY = "loan_calculator"

val commonModule = InjectionModule {
    module {
        single { androidContext().resources }
        single { AppDispatchers() }
        single<CoroutineScope>(named(APP_SCOPE)) { AppScope }
        single<SharedPreferences> {
            androidContext().getSharedPreferences(
                SHARED_PREFERENCES_KEY, 0
            )
        }
        single { Gson() }
        single {
            CacheDataStore(get<SharedPreferences>())
        } binds arrayOf(NetworkConfiguration::class, Cache::class)
        single { ThemeInteractor(cache = get()) }
    }
}
fun interface InjectionModule {
    fun create(): Module
}

