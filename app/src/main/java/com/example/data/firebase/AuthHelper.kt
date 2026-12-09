package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.MarketCountry
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Formats Bangladesh (+880) or India (+91) local phone input into strict E.164 format.
 * Returns null if invalid length/digits.
 */
fun normalizeSouthAsiaPhoneE164(country: MarketCountry, rawInput: String): String? {
    val digits = rawInput.filter { it.isDigit() }
    return when (country) {
        MarketCountry.BD -> {
            val local = when {
                digits.startsWith("880") -> digits.removePrefix("880")
                digits.startsWith("0") -> digits.drop(1)
                else -> digits
            }
            if (local.length == 10 && local.startsWith("1")) "+880$local" else null
        }
        MarketCountry.IN -> {
            val local = when {
                digits.startsWith("91") && digits.length == 12 -> digits.removePrefix("91")
                digits.startsWith("0") && digits.length == 11 -> digits.drop(1)
                else -> digits
            }
            if (local.length == 10 && local.first() in '6'..'9') "+91$local" else null
        }
    }
}

fun phoneE164ToDocKey(e164: String): String = e164.filter { it.isDigit() }

fun sendPhoneOtp(
    activity: Activity,
    e164PhoneNumber: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onInstantVerified: () -> Unit,
    onError: (String) -> Unit
) {
    val auth = Firebase.auth
    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            auth.signInWithCredential(credential)
                .addOnSuccessListener { onInstantVerified() }
                .addOnFailureListener { e ->
                    Log.e("PhoneAuth", "Auto-verification sign-in failed", e)
                    onError(e.localizedMessage ?: "OTP verification failed.")
                }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("PhoneAuth", "Phone OTP verification failed", e)
            val raw = e.localizedMessage ?: "Failed to send SMS OTP."
            val lower = raw.lowercase()
            val friendly = if (
                lower.contains("recaptcha") ||
                lower.contains("sitekey") ||
                lower.contains("missing_client_identifier") ||
                lower.contains("operation_not_allowed") ||
                lower.contains("not authorized")
            ) {
                "$raw — Enable Phone Sign-In and reCAPTCHA Enterprise / Play Integrity in Firebase Console, or use Google Sign-In below."
            } else {
                raw
            }
            onError(friendly)
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token)
        }
    }

    val builder = PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(e164PhoneNumber)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)

    if (resendToken != null) {
        builder.setForceResendingToken(resendToken)
    }

    PhoneAuthProvider.verifyPhoneNumber(builder.build())
}

fun verifyOtpCode(
    verificationId: String,
    smsCode: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanCode = smsCode.filter { it.isDigit() }
    if (cleanCode.length != 6) {
        onError("Enter the 6-digit OTP code.")
        return
    }
    scope.launch {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
            Firebase.auth.signInWithCredential(credential).await()
            onSuccess()
        } catch (e: Exception) {
            Log.e("PhoneAuth", "Invalid OTP sign-in", e)
            onError(e.localizedMessage ?: "Invalid OTP code.")
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val activityContext = context.findActivity()
                ?: throw IllegalStateException("Activity context required for sign-in")
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
