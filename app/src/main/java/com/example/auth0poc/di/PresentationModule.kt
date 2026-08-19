package com.example.auth0poc.di

import com.example.auth0poc.presentation.biometric.BiometricGateViewModel
import com.example.auth0poc.presentation.home.HomeViewModel
import com.example.auth0poc.presentation.login.LoginViewModel
import com.example.auth0poc.presentation.passkey.PasskeyViewModel
import com.example.auth0poc.presentation.passwordless.PasswordlessViewModel
import com.example.auth0poc.presentation.universal.UniversalLoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { PasswordlessViewModel(get(), get()) }
    viewModel { PasskeyViewModel(get(), get()) }
    viewModel { UniversalLoginViewModel(get()) }
    viewModel { BiometricGateViewModel(get(), get()) }
    viewModel { HomeViewModel(get()) }
}
