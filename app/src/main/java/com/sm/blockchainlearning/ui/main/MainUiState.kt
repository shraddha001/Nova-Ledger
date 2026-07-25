package com.sm.blockchainlearning.ui.main

import com.sm.blockchainlearning.domain.model.MarketAsset

data class MainUiState(
    val phoneDisplay: String = "",
    val isLoading: Boolean = false,
    val markets: List<MarketAsset> = emptyList(),
    val errorMessage: String? = null,
    val signedOut: Boolean = false
)
