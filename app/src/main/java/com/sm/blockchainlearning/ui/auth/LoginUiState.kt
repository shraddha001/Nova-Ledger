package com.sm.blockchainlearning.ui.auth

data class LoginUiState(
    val countryCode: String = "+91",
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigateToOtp: Boolean = false,
    val navigateToHome: Boolean = false
)
