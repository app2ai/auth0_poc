package com.example.auth0poc

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.example.auth0poc.presentation.navigation.Auth0PocNavHost

/**
 * Extends [FragmentActivity] (not just [ComponentActivity]) because Auth0's
 * `SecureCredentialsManager` biometric prompt needs a FragmentActivity to
 * anchor its DialogFragment to - see
 * [com.example.auth0poc.data.credentials.CredentialsManagerFactory].
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Auth0PocNavHost()
        }
    }
}
