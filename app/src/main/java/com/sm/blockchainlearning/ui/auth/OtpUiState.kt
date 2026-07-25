package com.sm.blockchainlearning.ui.auth

data class OtpUiState(
    val phoneDisplay: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val resendSecondsLeft: Int = 60,
    val canResend: Boolean = false,
    val navigateToHome: Boolean = false
)
