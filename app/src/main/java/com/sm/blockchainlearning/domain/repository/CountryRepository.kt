package com.sm.blockchainlearning.domain.repository

import com.sm.blockchainlearning.domain.model.Country
import com.sm.blockchainlearning.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface CountryRepository {
    fun getCountries(): Flow<Result<List<Country>>>
}
