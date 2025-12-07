package com.example.loancalculator

import android.app.Application
import com.example.loancalculator.common.commonModule
import com.example.loancalculator.di.featureModule
import com.example.loancalculator.di.interceptorModule
import com.example.loancalculator.di.networkModule
import com.example.loancalculator.di.repositoryModule
import com.example.loancalculator.di.storeModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MyApplication : Application()  {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MyApplication)
            androidLogger(Level.DEBUG)
            modules(
                commonModule.create(),
                interceptorModule,
                repositoryModule,
                networkModule,
                storeModule,
                featureModule
            )
        }

    }
}