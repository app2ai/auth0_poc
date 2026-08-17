package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.repository.AuthRepository

class HasStoredSessionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Boolean = repository.hasStoredSession()
}

class LogoutUseCase(private val repository: AuthRepository) {
    operator fun invoke() = repository.logout()
}
