package com.sm.blockchainlearning.data.repository

import com.sm.blockchainlearning.domain.model.MarketAsset
import com.sm.blockchainlearning.domain.repository.MarketRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketRepositoryImpl @Inject constructor() : MarketRepository {

    private val seed = listOf(
        MarketAsset("BTC", "Bitcoin", "BTC / USD", "$64,210.00", 1.8),
        MarketAsset("ETH", "Ethereum", "ETH / USD", "$3,420.55", -0.6),
        MarketAsset("SOL", "Solana", "SOL / USD", "$148.22", 3.4),
        MarketAsset("BNB", "BNB", "BNB / USD", "$582.10", 0.9),
        MarketAsset("XRP", "XRP", "XRP / USD", "$0.62", -1.2),
        MarketAsset("ADA", "Cardano", "ADA / USD", "$0.45", 2.1),
        MarketAsset("AVAX", "Avalanche", "AVAX / USD", "$36.80", 1.1),
        MarketAsset("DOT", "Polkadot", "DOT / USD", "$7.15", -0.4)
    )

    override fun observeMarkets(): Flow<List<MarketAsset>> = flow {
        emit(seed)
        while (true) {
            delay(8_000)
            emit(
                seed.map { asset ->
                    val jitter = ((-15..15).random()) / 100.0
                    asset.copy(changePercent = ((asset.changePercent + jitter) * 10).toInt() / 10.0)
                }
            )
        }
    }
}
