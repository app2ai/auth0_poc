package com.example.auth0poc.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoginChoiceScreen(
    onChooseEmailPassword: () -> Unit,
    onChoosePasswordless: () -> Unit,
    onChoosePasskey: () -> Unit,
    onChooseUniversalLogin: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Auth0 Native POC")
        Button(onClick = onChooseEmailPassword, modifier = Modifier) { Text("Email & password") }
        Button(onClick = onChoosePasswordless, modifier = Modifier) { Text("Passwordless (email code)") }
        Button(onClick = onChoosePasskey, modifier = Modifier) { Text("Passkey") }
        Button(onClick = onChooseUniversalLogin, modifier = Modifier) { Text("Universal Login (Auth0 hosted page)") }
    }
}