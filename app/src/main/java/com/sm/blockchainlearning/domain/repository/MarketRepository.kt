package com.sm.blockchainlearning.domain.repository

import com.sm.blockchainlearning.domain.model.MarketAsset
import kotlinx.coroutines.flow.Flow

interface MarketRepository {
    fun observeMarkets(): Flow<List<MarketAsset>>
}
