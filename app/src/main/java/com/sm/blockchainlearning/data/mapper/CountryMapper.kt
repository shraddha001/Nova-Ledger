package com.sm.blockchainlearning.data.mapper

import com.sm.blockchainlearning.data.remote.graphql.GetCountriesQuery
import com.sm.blockchainlearning.domain.model.Country

fun GetCountriesQuery.Country.toDomain(): Country = Country(
    code = code,
    name = name,
    capital = capital,
    emoji = emoji,
    currency = currency,
    continent = continent.name
)
