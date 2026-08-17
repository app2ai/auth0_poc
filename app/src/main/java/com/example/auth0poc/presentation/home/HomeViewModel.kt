package com.example.auth0poc.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth0poc.domain.usecase.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val logout: LogoutUseCase) : ViewModel() {

    private val navigateToLoginChannel = Channel<Unit>(Channel.BUFFERED)
    val navigateToLogin = navigateToLoginChannel.receiveAsFlow()

    fun onLogoutClicked() {
        viewModelScope.launch {
            logout()
            navigateToLoginChannel.send(Unit)
        }
    }
}
