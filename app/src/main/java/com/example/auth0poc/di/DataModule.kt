package com.example.auth0poc.di

import com.example.auth0poc.data.credentials.CredentialsManagerFactory
import com.example.auth0poc.data.passkey.AndroidCredentialManagerPasskeyAuthenticator
import com.example.auth0poc.data.remote.Auth0Provider
import com.example.auth0poc.data.repository.AuthRepositoryImpl
import com.example.auth0poc.domain.port.PasskeyDeviceAuthenticator
import com.example.auth0poc.domain.repository.AuthRepository
import com.google.gson.Gson
import org.koin.dsl.module

val dataModule = module {
    single { Gson() }
    single { Auth0Provider(get()) }
    single { CredentialsManagerFactory(get(), get<Auth0Provider>().authenticationApiClient) }
    single<PasskeyDeviceAuthenticator> { AndroidCredentialManagerPasskeyAuthenticator(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
}
