package com.sm.blockchainlearning.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sm.blockchainlearning.data.auth.AuthSessionCache
import com.sm.blockchainlearning.domain.model.OtpSendResult
import com.sm.blockchainlearning.domain.model.OtpVerifyResult
import com.sm.blockchainlearning.domain.repository.AuthRepository
import com.sm.blockchainlearning.util.PhoneNumberUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionCache: AuthSessionCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState())
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        val phone = sessionCache.phoneE164.orEmpty()
        _uiState.update {
            it.copy(phoneDisplay = PhoneNumberUtils.formatDisplay(phone))
        }
        startResendTimer()
    }

    fun onOtpChanged(value: String) {
        _uiState.update {
            it.copy(otp = value.filter { ch -> ch.isDigit() }.take(6), errorMessage = null)
        }
    }

    fun verifyOtp() {
        val code = _uiState.value.otp
        if (code.length != 6) {
            _uiState.update { it.copy(errorMessage = "Enter the 6-digit code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.verifyOtp(code)) {
                is OtpVerifyResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                }

                is OtpVerifyResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun resendOtp(activity: Activity) {
        if (!_uiState.value.canResend) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.resendOtp(activity)) {
                is OtpSendResult.CodeSent -> {
                    _uiState.update { it.copy(isLoading = false) }
                    startResendTimer()
                }

                is OtpSendResult.AutoVerified -> {
                    _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                }

                is OtpSendResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun onNavigatedHome() {
        _uiState.update { it.copy(navigateToHome = false) }
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(resendSecondsLeft = 60, canResend = false) }
        timerJob = viewModelScope.launch {
            for (second in 60 downTo 1) {
                _uiState.update { it.copy(resendSecondsLeft = second, canResend = false) }
                delay(1_000)
            }
            _uiState.update { it.copy(resendSecondsLeft = 0, canResend = true) }
        }
    }
}
