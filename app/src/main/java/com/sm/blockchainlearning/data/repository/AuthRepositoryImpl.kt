package com.sm.blockchainlearning.data.repository

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.sm.blockchainlearning.data.auth.AuthSessionCache
import com.sm.blockchainlearning.data.local.UserPreferences
import com.sm.blockchainlearning.domain.model.AuthUser
import com.sm.blockchainlearning.domain.model.OtpSendResult
import com.sm.blockchainlearning.domain.model.OtpVerifyResult
import com.sm.blockchainlearning.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val sessionCache: AuthSessionCache,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDomain())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override fun currentUser(): AuthUser? = firebaseAuth.currentUser?.toDomain()

    override suspend fun sendOtp(phoneE164: String, activity: Activity): OtpSendResult {
        sessionCache.phoneE164 = phoneE164
        return verifyPhoneNumber(
            phoneE164 = phoneE164,
            activity = activity,
            forceResendingToken = null
        )
    }

    override suspend fun resendOtp(activity: Activity): OtpSendResult {
        val phone = sessionCache.phoneE164
            ?: return OtpSendResult.Error("Phone number missing. Go back and try again.")
        return verifyPhoneNumber(
            phoneE164 = phone,
            activity = activity,
            forceResendingToken = sessionCache.resendToken
        )
    }

    override suspend fun verifyOtp(code: String): OtpVerifyResult {
        val verificationId = sessionCache.verificationId
            ?: return OtpVerifyResult.Error("Session expired. Request a new code.")

        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code.trim())
            signInWithCredential(credential)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            OtpVerifyResult.Error("Invalid verification code")
        } catch (e: Exception) {
            OtpVerifyResult.Error(e.message ?: "Could not verify code")
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
        sessionCache.clearAll()
        userPreferences.clearSession()
    }

    private suspend fun verifyPhoneNumber(
        phoneE164: String,
        activity: Activity,
        forceResendingToken: PhoneAuthProvider.ForceResendingToken?
    ): OtpSendResult = suspendCancellableCoroutine { continuation ->
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                if (!continuation.isActive) return
                // Auto-retrieval / instant verification
                firebaseAuth.signInWithCredential(credential)
                    .addOnCompleteListener { task ->
                        if (!continuation.isActive) return@addOnCompleteListener
                        if (task.isSuccessful) {
                            val user = task.result?.user?.toDomain()
                            if (user != null) {
                                continuation.resume(OtpSendResult.AutoVerified(user))
                            } else {
                                continuation.resume(OtpSendResult.Error("Auto verification failed"))
                            }
                        } else {
                            continuation.resume(
                                OtpSendResult.Error(
                                    task.exception?.message ?: "Auto verification failed"
                                )
                            )
                        }
                    }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                if (continuation.isActive) {
                    continuation.resume(OtpSendResult.Error(e.message ?: "Failed to send OTP"))
                }
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                sessionCache.verificationId = verificationId
                sessionCache.resendToken = token
                if (continuation.isActive) {
                    continuation.resume(OtpSendResult.CodeSent(verificationId))
                }
            }
        }

        val builder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        forceResendingToken?.let { builder.setForceResendingToken(it) }

        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    private suspend fun signInWithCredential(credential: PhoneAuthCredential): OtpVerifyResult {
        return try {
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user?.toDomain()
                ?: return OtpVerifyResult.Error("Sign-in failed")

            val phone = sessionCache.phoneE164 ?: user.phoneNumber.orEmpty()
            val countryCode = sessionCache.countryCode ?: "+91"
            userPreferences.saveSession(user.uid, phone, countryCode)
            sessionCache.clearVerification()
            OtpVerifyResult.Success(user)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            OtpVerifyResult.Error("Invalid verification code")
        } catch (e: Exception) {
            OtpVerifyResult.Error(e.message ?: "Could not verify code")
        }
    }

    private fun com.google.firebase.auth.FirebaseUser.toDomain(): AuthUser =
        AuthUser(uid = uid, phoneNumber = phoneNumber)
}
