package com.sm.blockchainlearning.data.auth

import com.google.firebase.auth.PhoneAuthProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthSessionCache @Inject constructor() {
    @Volatile
    var verificationId: String? = null

    @Volatile
    var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    @Volatile
    var phoneE164: String? = null

    @Volatile
    var countryCode: String? = null

    fun clearVerification() {
        verificationId = null
        resendToken = null
    }

    fun clearAll() {
        clearVerification()
        phoneE164 = null
        countryCode = null
    }
}
