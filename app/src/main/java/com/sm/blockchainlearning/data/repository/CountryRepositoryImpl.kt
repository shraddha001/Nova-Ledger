package com.sm.blockchainlearning.data.repository

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.sm.blockchainlearning.data.mapper.toDomain
import com.sm.blockchainlearning.data.remote.graphql.GetCountriesQuery
import com.sm.blockchainlearning.domain.model.Country
import com.sm.blockchainlearning.domain.model.Result
import com.sm.blockchainlearning.domain.repository.CountryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountryRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
) : CountryRepository {

    override fun getCountries(): Flow<Result<List<Country>>> = flow {
        emit(Result.Loading)
        try {
            val response = apolloClient.query(GetCountriesQuery()).execute()

            if (response.hasErrors()) {
                val message = response.errors
                    ?.joinToString { it.message }
                    ?: "Unknown GraphQL error"
                emit(Result.Error(message))
                return@flow
            }

            val countries = response.data
                ?.countries
                ?.map { it.toDomain() }
                .orEmpty()

            emit(Result.Success(countries))
        } catch (e: ApolloException) {
            emit(Result.Error(e.message ?: "Network error", e))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unexpected error", e))
        }
    }.flowOn(Dispatchers.IO)
}
