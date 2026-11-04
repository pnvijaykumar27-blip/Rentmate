package com.smamove.rentmate.utils

import android.content.Context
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
 * AndroidX Biometric Helper for RentMate AI.
 * Handles fingerprint and facial recognition across devices with fallback handling.
 * Never stores raw biometric data; authentication status is handled entirely by Android Keystore / OS.
 */
object BiometricHelper {
    private const val TAG = "BiometricHelper"

    private const val AUTHENTICATORS =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun checkBiometricAvailability(context: Context): BiometricStatus {
        val biometricManager = BiometricManager.from(context)
        return when (biometricManager.canAuthenticate(AUTHENTICATORS)) {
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
                BiometricStatus.HardwareUnavailable("Biometric authentication is not supported or disabled.")
            }
        }
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "RentMate AI Biometric Authentication",
        subtitle: String = "Confirm your fingerprint or face to proceed",
        negativeButtonText: String = "Use Password / Cancel",
        onSuccess: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit = { _, _ -> },
        onFailed: () -> Unit = {}
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()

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
                    onError(errorCode, errString)
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Log.w(TAG, "Biometric authentication failed (unrecognized credential).")
                    onFailed()
                }
            }
        )

        biometricPrompt.authenticate(promptInfo)
    }
}
