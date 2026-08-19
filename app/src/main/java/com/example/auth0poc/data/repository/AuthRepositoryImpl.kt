package com.example.auth0poc.data.repository

import android.app.Activity
import androidx.fragment.app.FragmentActivity
import com.auth0.android.authentication.AuthenticationException
import com.auth0.android.authentication.storage.CredentialsManagerException
import com.auth0.android.authentication.storage.SecureCredentialsManager
import com.auth0.android.authentication.AuthenticationAPIClient
import com.auth0.android.jwt.JWT
import com.auth0.android.authentication.PasswordlessType
import com.auth0.android.callback.Callback
import com.auth0.android.provider.WebAuthProvider
import com.auth0.android.request.PublicKeyCredentials
import com.auth0.android.request.UserData
import com.auth0.android.result.Credentials
import com.auth0.android.result.PasskeyChallenge
import com.auth0.android.result.PasskeyRegistrationChallenge
import com.example.auth0poc.data.credentials.CredentialsManagerFactory
import com.example.auth0poc.data.remote.Auth0Provider
import com.example.auth0poc.domain.model.AuthFailure
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.model.PasskeyCeremonyOptions
import com.example.auth0poc.domain.repository.AuthRepository
import com.google.gson.Gson
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.jvm.java

class AuthRepositoryImpl(
    private val auth0Provider: Auth0Provider,
    private val credentialsManagerFactory: CredentialsManagerFactory,
    private val gson: Gson
) : AuthRepository {

    private val apiClient: AuthenticationAPIClient get() = auth0Provider.authenticationApiClient
    private val storageManager: SecureCredentialsManager by lazy { credentialsManagerFactory.createStorageManager() }

    // ---------------------------------------------------------------------
    // Email / password
    // ---------------------------------------------------------------------

    override suspend fun loginWithPassword(email: String, password: String): AuthResult<AuthSession> = runCatchingAuth {
        val credentials = apiClient
            .login(email, password, auth0Provider.databaseConnection)
            .validateClaims()
            .await()
        credentials.also { storageManager.saveCredentials(it) }.toAuthSession()
    }

    // ---------------------------------------------------------------------
    // Universal Login (Auth0-hosted page, via Custom Tabs)
    // ---------------------------------------------------------------------

    override suspend fun loginWithUniversalLogin(hostActivity: Any): AuthResult<AuthSession> {
        val activity = hostActivity as? Activity
            ?: return AuthResult.Failure(AuthFailure.Unknown("hostActivity must be an Activity"))
        return suspendCancellableCoroutine { continuation ->
            WebAuthProvider.login(auth0Provider.account)
                .withScheme(auth0Provider.scheme)
                .start(activity, object : Callback<Credentials, AuthenticationException> {
                    override fun onSuccess(result: Credentials) {
                        storageManager.saveCredentials(result)
                        continuation.resume(AuthResult.Success(result.toAuthSession()))
                    }

                    override fun onFailure(error: AuthenticationException) {
                        continuation.resume(AuthResult.Failure(error.toAuthFailure()))
                    }
                })
        }
    }

    // ---------------------------------------------------------------------
    // Passwordless
    // ---------------------------------------------------------------------

    override suspend fun startPasswordlessLogin(email: String): AuthResult<Unit> = runCatchingAuth {
        apiClient
            .passwordlessWithEmail(email, PasswordlessType.CODE, auth0Provider.passwordlessConnection)
            .await()
    }

    override suspend fun verifyPasswordlessCode(email: String, code: String): AuthResult<AuthSession> = runCatchingAuth {
        val credentials = apiClient
            .loginWithEmail(email, code, auth0Provider.passwordlessConnection)
            .validateClaims()
            .await()
        credentials.also { storageManager.saveCredentials(it) }.toAuthSession()
    }

    // ---------------------------------------------------------------------
    // Passkey sign-up
    // ---------------------------------------------------------------------

    override suspend fun requestPasskeySignUpOptions(email: String): AuthResult<PasskeyCeremonyOptions> = runCatchingAuth {
        val challenge: PasskeyRegistrationChallenge = apiClient
            .signupWithPasskey(UserData(email = email), auth0Provider.databaseConnection)
            .await()
        PasskeyCeremonyOptions(
            sessionId = challenge.authSession,
            publicKeyOptionsJson = gson.toJson(challenge.authParamsPublicKey)
        )
    }

    override suspend fun completePasskeySignUp(sessionId: String, registrationResponseJson: String): AuthResult<AuthSession> =
        verifyPasskeyAndSave(sessionId, registrationResponseJson)

    // ---------------------------------------------------------------------
    // Passkey login
    // ---------------------------------------------------------------------

    override suspend fun requestPasskeyLoginOptions(): AuthResult<PasskeyCeremonyOptions> = runCatchingAuth {
        val challenge: PasskeyChallenge = apiClient
            .passkeyChallenge(auth0Provider.databaseConnection)
            .await()
        PasskeyCeremonyOptions(
            sessionId = challenge.authSession,
            publicKeyOptionsJson = gson.toJson(challenge.authParamsPublicKey)
        )
    }

    override suspend fun completePasskeyLogin(sessionId: String, authenticationResponseJson: String): AuthResult<AuthSession> =
        verifyPasskeyAndSave(sessionId, authenticationResponseJson)

    /** Shared by sign-up and login: both ceremonies finish with `signinWithPasskey`. */
    private suspend fun verifyPasskeyAndSave(sessionId: String, credentialResponseJson: String): AuthResult<AuthSession> = runCatchingAuth {
        val publicKeyCredentials = gson.fromJson(credentialResponseJson, PublicKeyCredentials::class.java)
        val credentials = apiClient
            .signinWithPasskey(sessionId, publicKeyCredentials, auth0Provider.databaseConnection)
            .validateClaims()
            .await()
        credentials.also { storageManager.saveCredentials(it) }.toAuthSession()
    }

    // ---------------------------------------------------------------------
    // Session / biometric gate
    // ---------------------------------------------------------------------

    override suspend fun getSessionWithBiometricGate(hostActivity: Any): AuthResult<AuthSession> {
        val activity = hostActivity as? FragmentActivity
            ?: return AuthResult.Failure(AuthFailure.Unknown("hostActivity must be a FragmentActivity"))
        val biometricManager = credentialsManagerFactory.createBiometricGatedManager(activity)
        return suspendCancellableCoroutine { continuation ->
            biometricManager.getCredentials(object : com.auth0.android.callback.Callback<Credentials, CredentialsManagerException> {
                override fun onSuccess(result: Credentials) {
                    continuation.resume(AuthResult.Success(result.toAuthSession()))
                }

                override fun onFailure(error: CredentialsManagerException) {
                    continuation.resume(AuthResult.Failure(AuthFailure.Unknown(error.message ?: "Biometric unlock failed")))
                }
            })
        }
    }

    override fun hasStoredSession(): Boolean = storageManager.hasValidCredentials()

    override fun logout() = storageManager.clearCredentials()

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private suspend inline fun <T> runCatchingAuth(crossinline block: suspend () -> T): AuthResult<T> = try {
        AuthResult.Success(block())
    } catch (e: AuthenticationException) {
        AuthResult.Failure(e.toAuthFailure())
    } catch (e: Exception) {
        AuthResult.Failure(AuthFailure.Unknown(e.message ?: "Unknown error"))
    }

    private fun AuthenticationException.toAuthFailure(): AuthFailure = when {
        isMultifactorRequired -> AuthFailure.MfaRequired(mfaRequiredErrorPayload?.mfaToken.orEmpty())
        isNetworkError -> AuthFailure.Network("network error")
        else -> AuthFailure.InvalidCredentials("Authentication failed")
    }

    private fun Credentials.toAuthSession(): AuthSession {
        val jwt = JWT(idToken)
        return AuthSession(
            userId = jwt.subject.orEmpty(),
            name = jwt.claims["name"]?.asString(),
            email = jwt.claims["email"]?.asString(),
            idToken = idToken,
            accessToken = accessToken,
            expiresAtEpochMillis = expiresAt.time
        )
    }
}