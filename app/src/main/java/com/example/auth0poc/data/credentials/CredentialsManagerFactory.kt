package com.example.auth0poc.data.credentials

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.auth0.android.authentication.AuthenticationAPIClient
import com.auth0.android.authentication.storage.AuthenticationLevel
import com.auth0.android.authentication.storage.BiometricPolicy
import com.auth0.android.authentication.storage.LocalAuthenticationOptions
import com.auth0.android.authentication.storage.SecureCredentialsManager
import com.auth0.android.authentication.storage.SharedPreferencesStorage

/**
 * Builds instances of Auth0's `SecureCredentialsManager`, which handles
 * encrypted local storage of tokens and (optionally) gates retrieval behind
 * the device's biometric / lock-screen prompt.
 *
 * Both managers share the same on-disk [SharedPreferencesStorage], so a
 * session saved by the plain instance can be unlocked by the biometric
 * instance and vice versa.
 */
class CredentialsManagerFactory(
    private val appContext: Context,
    private val apiClient: AuthenticationAPIClient
) {

    private val storage by lazy { SharedPreferencesStorage(appContext) }

    /** Used right after any successful login to persist the session (no prompt). */
    fun createStorageManager(): SecureCredentialsManager =
        SecureCredentialsManager(
            apiClient = apiClient,
            context = appContext,
            storage = storage,
            // account
        )

    /**
     * Used by the biometric-gate screen. Retrieving credentials from this
     * instance will show the device's biometric / lock-screen prompt,
     * governed by [LocalAuthenticationOptions].
     */
    fun createBiometricGatedManager(hostActivity: FragmentActivity): SecureCredentialsManager {
        val options = LocalAuthenticationOptions.Builder()
            .setTitle("Unlock Auth0 POC")
            .setDescription("Confirm your identity to continue")
            .setAuthenticationLevel(AuthenticationLevel.STRONG)
            .setDeviceCredentialFallback(true)
            .setPolicy(BiometricPolicy.Session(300)) // re-prompt after 5 minutes of inactivity
            .build()
        return SecureCredentialsManager(apiClient, appContext, storage, hostActivity, options)
    }
}
