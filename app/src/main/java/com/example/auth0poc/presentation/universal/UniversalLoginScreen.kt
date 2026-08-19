package com.example.auth0poc.presentation.universal

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
 * Signs in via Auth0's hosted login page (Universal Login), opened in a
 * Custom Tab. Unlike the other three screens, this one hands off to the
 * browser/Custom Tab entirely - there's no form here, just a single action.
 */
@Composable
fun UniversalLoginScreen(
    onNavigateHome: () -> Unit,
    viewModel: UniversalLoginViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val activity = LocalContext.current as Activity

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                UniversalLoginEffect.NavigateHome -> onNavigateHome()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Universal Login")
        Text("Signs in through Auth0's hosted login page, opened in a Custom Tab instead of the native form.")

        Button(
            onClick = { viewModel.onIntent(UniversalLoginIntent.LoginClicked(activity)) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp)) else Text("Continue with Auth0")
        }

        state.errorMessage?.let { Text(it) }
    }
}