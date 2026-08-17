package com.example.auth0poc.domain.model

/**
 * Explicit success/failure wrapper (instead of throwing) so every layer above
 * the repository can pattern-match without needing to know about exceptions
 * thrown by the Auth0 SDK or Android's Credential Manager.
 */
sealed class AuthResult<out T> {
    data class Success<T>(val value: T) : AuthResult<T>()
    data class Failure(val error: AuthFailure) : AuthResult<Nothing>()
}

inline fun <T, R> AuthResult<T>.map(transform: (T) -> R): AuthResult<R> = when (this) {
    is AuthResult.Success -> AuthResult.Success(transform(value))
    is AuthResult.Failure -> this
}
