package com.sm.blockchainlearning.domain.model

data class MarketAsset(
    val symbol: String,
    val name: String,
    val pair: String,
    val priceLabel: String,
    val changePercent: Double
)
