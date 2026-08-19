package com.example.auth0poc.di

import com.example.auth0poc.domain.usecase.HasStoredSessionUseCase
import com.example.auth0poc.domain.usecase.LoginWithPasskeyUseCase
import com.example.auth0poc.domain.usecase.LoginWithPasswordUseCase
import com.example.auth0poc.domain.usecase.LoginWithUniversalLoginUseCase
import com.example.auth0poc.domain.usecase.LogoutUseCase
import com.example.auth0poc.domain.usecase.RegisterPasskeyUseCase
import com.example.auth0poc.domain.usecase.StartPasswordlessLoginUseCase
import com.example.auth0poc.domain.usecase.UnlockSessionWithBiometricUseCase
import com.example.auth0poc.domain.usecase.VerifyPasswordlessCodeUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { LoginWithPasswordUseCase(get()) }
    factory { LoginWithUniversalLoginUseCase(get()) }
    factory { StartPasswordlessLoginUseCase(get()) }
    factory { VerifyPasswordlessCodeUseCase(get()) }
    factory { RegisterPasskeyUseCase(get(), get()) }
    factory { LoginWithPasskeyUseCase(get(), get()) }
    factory { UnlockSessionWithBiometricUseCase(get()) }
    factory { HasStoredSessionUseCase(get()) }
    factory { LogoutUseCase(get()) }
}