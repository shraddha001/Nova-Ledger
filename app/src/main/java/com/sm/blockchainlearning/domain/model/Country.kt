package com.sm.blockchainlearning.domain.model

data class Country(
    val code: String,
    val name: String,
    val capital: String?,
    val emoji: String,
    val currency: String?,
    val continent: String
)
