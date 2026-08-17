package com.example.auth0poc.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Generic MVI base class.
 *
 * Every feature ViewModel extends this with its own [UiState], [UiIntent],
 * and [UiEffect] implementations and only has to implement [handleIntent].
 * This is the one place the State/Intent/Effect -> Flow/Channel plumbing
 * lives, so individual ViewModels stay focused purely on their own business
 * rules (Single Responsibility).
 */
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlowPublic()

    private val effectChannel = Channel<E>(Channel.BUFFERED)
    val effect = effectChannel.receiveAsFlow()

    fun onIntent(intent: I) {
        viewModelScope.launch { handleIntent(intent) }
    }

    protected abstract suspend fun handleIntent(intent: I)

    protected fun setState(reducer: S.() -> S) {
        _state.value = state.value.reducer()
    }

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { effectChannel.send(effect) }
    }

    private fun MutableStateFlow<S>.asStateFlowPublic(): StateFlow<S> = this
}
