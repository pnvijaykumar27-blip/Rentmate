package com.smamove.rentmate.utils

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

sealed class BiometricStatus {
    object Available : BiometricStatus()
    data class NotEnrolled(val message: String) : BiometricStatus()
    data class NoHardware(val message: String) : BiometricStatus()
    data class HardwareUnavailable(val message: String) : BiometricStatus()
    data class SecurityUpdateRequired(val message: String) : BiometricStatus()
}

/**
 * Extension to safely resolve FragmentActivity from any Compose Context,
 * unwrapping ContextThemeWrapper or other ContextWrappers as needed.
 */
fun Context.findFragmentActivity(): FragmentActivity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * AndroidX Biometric Helper for RentMate AI.
 * Handles fingerprint and facial recognition across devices with fallback handling.
 * Never stores raw biometric data; authentication status is handled entirely by Android Keystore / OS.
 */
object BiometricHelper {
    private const val TAG = "BiometricHelper"

    fun checkBiometricAvailability(context: Context): BiometricStatus {
        val biometricManager = BiometricManager.from(context)
        val canAuth = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
        } else {
            @Suppress("DEPRECATION")
            biometricManager.canAuthenticate()
        }

        return when (canAuth) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                BiometricStatus.Available
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                BiometricStatus.NoHardware("This device does not have a biometric sensor.")
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                BiometricStatus.HardwareUnavailable("Biometric hardware is currently unavailable. Try again later.")
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                BiometricStatus.NotEnrolled("No fingerprint or face enrolled. Set up biometrics in your phone's Settings.")
            }
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> {
                BiometricStatus.SecurityUpdateRequired("A security update is required to enable biometric features.")
            }
            else -> {
                BiometricStatus.HardwareUnavailable("Biometric authentication is not supported or disabled on this device.")
            }
        }
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "RentMate AI Biometric Authentication",
        subtitle: String = "Touch the fingerprint sensor to sign in",
        negativeButtonText: String = "Use Password",
        onSuccess: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit = { _, _ -> },
        onCancelled: () -> Unit = {},
        onFailed: () -> Unit = {}
    ) {
        // 1. Pre-flight check: ensure biometrics is currently available
        val availability = checkBiometricAvailability(activity)
        if (availability !is BiometricStatus.Available) {
            val (code, msg) = when (availability) {
                is BiometricStatus.NoHardware -> Pair(BiometricPrompt.ERROR_HW_NOT_PRESENT, availability.message)
                is BiometricStatus.NotEnrolled -> Pair(BiometricPrompt.ERROR_NO_BIOMETRICS, availability.message)
                is BiometricStatus.HardwareUnavailable -> Pair(BiometricPrompt.ERROR_HW_UNAVAILABLE, availability.message)
                is BiometricStatus.SecurityUpdateRequired -> Pair(BiometricPrompt.ERROR_SECURITY_UPDATE_REQUIRED, availability.message)
                else -> Pair(BiometricPrompt.ERROR_HW_UNAVAILABLE, "Biometric authentication is not available.")
            }
            Log.w(TAG, "Biometric prompt skipped: $msg")
            onError(code, msg)
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)

        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
        }

        val promptInfo = builder.build()

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Log.d(TAG, "Biometric authentication succeeded.")
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Log.w(TAG, "Biometric authentication error ($errorCode): $errString")
                    when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_CANCELED -> {
                            Log.d(TAG, "User cancelled biometric prompt.")
                            onCancelled()
                        }
                        BiometricPrompt.ERROR_LOCKOUT -> {
                            onError(errorCode, "Too many failed attempts. Biometric sensor is temporarily locked. Please sign in with your password.")
                        }
                        BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                            onError(errorCode, "Biometric authentication is locked. Please unlock with your device PIN or password.")
                        }
                        BiometricPrompt.ERROR_NO_BIOMETRICS -> {
                            onError(errorCode, "No biometric credentials registered on this device. Please enroll fingerprint in Settings.")
                        }
                        BiometricPrompt.ERROR_HW_NOT_PRESENT -> {
                            onError(errorCode, "This device does not have biometric hardware.")
                        }
                        BiometricPrompt.ERROR_HW_UNAVAILABLE -> {
                            onError(errorCode, "Biometric sensor is busy or temporarily unavailable. Please try again.")
                        }
                        else -> {
                            onError(errorCode, errString)
                        }
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Log.w(TAG, "Biometric authentication failed (unrecognized credential).")
                    onFailed()
                }
            }
        )

        try {
            biometricPrompt.authenticate(promptInfo)
            Log.d(TAG, "Native BiometricPrompt launched successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch BiometricPrompt: ${e.message}", e)
            onError(BiometricPrompt.ERROR_HW_UNAVAILABLE, e.localizedMessage ?: "Unable to display biometric prompt.")
        }
    }
}
