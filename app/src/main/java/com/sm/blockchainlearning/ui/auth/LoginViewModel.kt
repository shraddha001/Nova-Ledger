package com.sm.blockchainlearning.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sm.blockchainlearning.data.auth.AuthSessionCache
import com.sm.blockchainlearning.data.local.UserPreferences
import com.sm.blockchainlearning.domain.model.OtpSendResult
import com.sm.blockchainlearning.domain.repository.AuthRepository
import com.sm.blockchainlearning.util.PhoneNumberUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferences,
    private val sessionCache: AuthSessionCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val code = userPreferences.lastCountryCode.first() ?: "+91"
            val stored = userPreferences.lastPhone.first().orEmpty()
            val national = when {
                stored.startsWith("+") -> stored.removePrefix(code).filter { it.isDigit() }
                else -> stored.filter { it.isDigit() }
            }
            _uiState.update {
                it.copy(countryCode = code, phoneNumber = national)
            }
        }
    }

    fun onCountryCodeChanged(value: String) {
        _uiState.update { it.copy(countryCode = value, errorMessage = null) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }
    }

    fun sendOtp(activity: Activity) {
        val state = _uiState.value
        val e164 = PhoneNumberUtils.toE164(state.countryCode, state.phoneNumber)
        if (e164 == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid phone number") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            userPreferences.savePhoneDraft(state.countryCode.trim(), state.phoneNumber.filter { it.isDigit() })
            sessionCache.countryCode = state.countryCode.trim().let {
                if (it.startsWith("+")) it else "+$it"
            }

            when (val result = authRepository.sendOtp(e164, activity)) {
                is OtpSendResult.CodeSent -> {
                    _uiState.update {
                        it.copy(isLoading = false, navigateToOtp = true)
                    }
                }

                is OtpSendResult.AutoVerified -> {
                    userPreferences.saveSession(
                        uid = result.user.uid,
                        phoneE164 = e164,
                        countryCode = sessionCache.countryCode ?: "+91"
                    )
                    _uiState.update {
                        it.copy(isLoading = false, navigateToHome = true)
                    }
                }

                is OtpSendResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update {
            it.copy(navigateToOtp = false, navigateToHome = false)
        }
    }
}
