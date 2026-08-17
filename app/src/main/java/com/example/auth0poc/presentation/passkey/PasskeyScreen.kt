package com.example.auth0poc.presentation.passkey

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

/**
 * Sign up with a brand-new passkey, or log in with one already enrolled on
 * this device. Both actions need the hosting [Activity] because Android's
 * Credential Manager anchors its system UI to it.
 */
@Composable
fun PasskeyScreen(
    onNavigateHome: () -> Unit,
    viewModel: PasskeyViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val activity = LocalContext.current as Activity

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PasskeyEffect.NavigateHome -> onNavigateHome()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Passkeys")

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onIntent(PasskeyIntent.EmailChanged(it)) },
            label = { Text("Email (needed to create a new passkey)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.onIntent(PasskeyIntent.SignUpClicked(activity)) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create a new passkey") }

        OutlinedButton(
            onClick = { viewModel.onIntent(PasskeyIntent.LoginClicked(activity)) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log in with an existing passkey") }

        state.errorMessage?.let { Text(it) }
    }
}
