package com.example.auth0poc

import android.app.Application
import com.example.auth0poc.di.dataModule
import com.example.auth0poc.di.domainModule
import com.example.auth0poc.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class Auth0PocApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@Auth0PocApplication)
            modules(dataModule, domainModule, presentationModule)
        }
    }
}
