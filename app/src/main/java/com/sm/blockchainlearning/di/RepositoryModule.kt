package com.sm.blockchainlearning.di

import com.google.firebase.auth.FirebaseAuth
import com.sm.blockchainlearning.data.repository.AuthRepositoryImpl
import com.sm.blockchainlearning.data.repository.CountryRepositoryImpl
import com.sm.blockchainlearning.data.repository.MarketRepositoryImpl
import com.sm.blockchainlearning.domain.repository.AuthRepository
import com.sm.blockchainlearning.domain.repository.CountryRepository
import com.sm.blockchainlearning.domain.repository.MarketRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCountryRepository(
        impl: CountryRepositoryImpl
    ): CountryRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindMarketRepository(
        impl: MarketRepositoryImpl
    ): MarketRepository
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
