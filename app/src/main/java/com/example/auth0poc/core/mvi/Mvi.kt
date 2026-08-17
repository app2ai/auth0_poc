package com.example.auth0poc.core.mvi

/**
 * Marker interfaces used by every feature's Contract. Keeping them as plain
 * markers (Interface Segregation) means the base [MviViewModel] never needs
 * to know anything about a specific feature's shape.
 */
interface UiState
interface UiIntent
interface UiEffect
