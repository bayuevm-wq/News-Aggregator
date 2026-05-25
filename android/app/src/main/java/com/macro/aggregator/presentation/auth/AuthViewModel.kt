package com.macro.aggregator.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val error: String) : AuthState()
    data class OtpRequired(val email: String) : AuthState()
    data class Authenticated(val email: String, val token: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Please enter email and password.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(1000) // Simulate network delay
            if (email.contains("@") && password.length >= 6) {
                // To showcase the OTP screen, trigger it for any user
                _authState.value = AuthState.OtpRequired(email.lowercase().trim())
            } else {
                _authState.value = AuthState.Error("Invalid credentials. Try standard email and a 6+ char password.")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("All fields are required.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(1000)
            if (email.contains("@") && password.length >= 6) {
                _authState.value = AuthState.OtpRequired(email.lowercase().trim())
            } else {
                _authState.value = AuthState.Error("Please enter a valid email and 6+ char password.")
            }
        }
    }

    fun verifyOtp(email: String, pin: String) {
        if (pin.length < 4) {
            _authState.value = AuthState.Error("Please enter a full 4-digit code.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(1000)
            if (pin == "1234") {
                _authState.value = AuthState.Authenticated(email, "mock-jwt-token-val-android-123")
            } else {
                _authState.value = AuthState.Error("Incorrect PIN. Enter '1234' to unlock.")
            }
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _authState.value = AuthState.Error("Please enter a valid email.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(1000)
            _authState.value = AuthState.Success("Password recovery instructions sent to $email.")
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
