package com.sm.blockchainlearning.domain.model

sealed class OtpSendResult {
    data class CodeSent(val verificationId: String) : OtpSendResult()
    data class AutoVerified(val user: AuthUser) : OtpSendResult()
    data class Error(val message: String) : OtpSendResult()
}

sealed class OtpVerifyResult {
    data class Success(val user: AuthUser) : OtpVerifyResult()
    data class Error(val message: String) : OtpVerifyResult()
}
