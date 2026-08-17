package com.example.auth0poc.data.passkey

import android.app.Activity
import android.content.Context
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.GetCredentialException
import com.example.auth0poc.domain.port.PasskeyDeviceAuthenticator

/**
 * Talks to Android's Jetpack Credential Manager to run the two WebAuthn
 * ceremonies (create / get a passkey). This is the only class in the app
 * that imports `androidx.credentials.*`.
 *
 * [hostActivity] is accepted as `Any` on the port to keep the domain module
 * framework-agnostic; it is cast back to [Activity] here, right at the edge.
 */
class AndroidCredentialManagerPasskeyAuthenticator(
    private val appContext: Context
) : PasskeyDeviceAuthenticator {

    private val credentialManager by lazy { CredentialManager.create(appContext) }

    override suspend fun createPasskey(hostActivity: Any, publicKeyCreationOptionsJson: String): Result<String> {
        val activity = hostActivity as? Activity
            ?: return Result.failure(IllegalArgumentException("hostActivity must be an Activity"))
        return try {
            val request = CreatePublicKeyCredentialRequest(publicKeyCreationOptionsJson)
            val response = credentialManager.createCredential(activity, request) as CreatePublicKeyCredentialResponse
            Result.success(response.registrationResponseJson)
        } catch (e: CreateCredentialException) {
            Result.failure(e)
        }
    }

    override suspend fun getPasskey(hostActivity: Any, publicKeyRequestOptionsJson: String): Result<String> {
        val activity = hostActivity as? Activity
            ?: return Result.failure(IllegalArgumentException("hostActivity must be an Activity"))
        return try {
            val option = GetPublicKeyCredentialOption(publicKeyRequestOptionsJson)
            val request = GetCredentialRequest(listOf(option))
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential as? PublicKeyCredential
                ?: return Result.failure(IllegalStateException("Unexpected credential type returned"))
            Result.success(credential.authenticationResponseJson)
        } catch (e: GetCredentialException) {
            Result.failure(e)
        }
    }
}
