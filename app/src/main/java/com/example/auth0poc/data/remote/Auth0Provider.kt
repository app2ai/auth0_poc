package com.example.auth0poc.data.remote

import android.content.Context
import com.auth0.android.Auth0
import com.auth0.android.authentication.AuthenticationAPIClient
import com.example.auth0poc.R

/**
 * Single place that knows how to build the Auth0 SDK's entry points. Nothing
 * outside `data.remote` touches [Auth0] or [AuthenticationAPIClient]
 * directly - everything else goes through [AuthRepositoryImpl].
 */
class Auth0Provider(context: Context) {

    val account: Auth0 = Auth0.getInstance(
        context.getString(R.string.auth0_client_id),
        context.getString(R.string.auth0_domain)
    )

    val authenticationApiClient: AuthenticationAPIClient by lazy {
        AuthenticationAPIClient(account)
    }

    val databaseConnection: String = context.getString(R.string.auth0_db_connection)
    val passwordlessConnection: String = context.getString(R.string.auth0_passwordless_connection)
    val scheme: String = context.getString(R.string.auth0_scheme)
}
