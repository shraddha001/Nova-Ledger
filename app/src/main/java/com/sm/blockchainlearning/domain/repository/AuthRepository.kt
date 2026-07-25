package com.sm.blockchainlearning.domain.repository

import android.app.Activity
import com.sm.blockchainlearning.domain.model.AuthUser
import com.sm.blockchainlearning.domain.model.OtpSendResult
import com.sm.blockchainlearning.domain.model.OtpVerifyResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthUser?>

    fun currentUser(): AuthUser?

    suspend fun sendOtp(phoneE164: String, activity: Activity): OtpSendResult

    suspend fun resendOtp(activity: Activity): OtpSendResult

    suspend fun verifyOtp(code: String): OtpVerifyResult

    suspend fun signOut()
}
