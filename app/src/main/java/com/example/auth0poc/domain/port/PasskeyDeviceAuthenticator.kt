package com.example.auth0poc.domain.port

/**
 * Port (in the Clean Architecture sense) for whatever performs the actual
 * on-device WebAuthn ceremony - Android's Credential Manager in this app.
 *
 * The domain layer only knows it can hand over a JSON payload describing the
 * ceremony and get a JSON response back; it has no dependency on
 * androidx.credentials or any Activity type. [android.app.Activity] is the
 * one pragmatic exception: Credential Manager's UI has to anchor to an
 * Activity, so the interface accepts an opaque `hostActivity: Any` that the
 * real implementation casts internally - this keeps the *type* out of the
 * domain module's dependencies while still letting the call flow top-down
 * from the composable/ViewModel that has the Activity.
 */
interface PasskeyDeviceAuthenticator {

    /** Runs the "create a new passkey" ceremony. Returns the registration response JSON. */
    suspend fun createPasskey(hostActivity: Any, publicKeyCreationOptionsJson: String): Result<String>

    /** Runs the "sign in with an existing passkey" ceremony. Returns the authentication response JSON. */
    suspend fun getPasskey(hostActivity: Any, publicKeyRequestOptionsJson: String): Result<String>
}
