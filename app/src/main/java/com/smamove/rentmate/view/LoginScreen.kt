package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppOutlinedButton
import com.smamove.rentmate.components.AppTextField
import com.smamove.rentmate.data.local.SettingsDataStore
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.BiometricHelper
import com.smamove.rentmate.utils.BiometricStatus
import com.smamove.rentmate.utils.findFragmentActivity

@Composable
fun LoginScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    successMessage: String? = null,
    onLoginClick: (String, String) -> Unit,
    onBiometricLoginClick: (() -> Unit)? = null,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore.getInstance(context) }
    val isBiometricEnabled by settingsDataStore.isBiometricEnabled.collectAsState(initial = false)
    val hasBiometricCredentials = remember { TokenManager.hasBiometricCredentials() }
    val biometricAvailability = remember(context) { BiometricHelper.checkBiometricAvailability(context) }
    val isBiometricHardwareAvailable = biometricAvailability is BiometricStatus.Available || biometricAvailability is BiometricStatus.NotEnrolled

    val shouldShowBiometric = isBiometricEnabled || hasBiometricCredentials || (isBiometricHardwareAvailable && TokenManager.getSavedUser() != null)

    var email by remember { mutableStateOf(TokenManager.getSavedUser()?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val activeError = errorMessage ?: localError

    Scaffold(
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, AppColors.BorderLight, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppColors.PrimaryGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RentMate",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Key Icon Circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEFFDF5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VpnKey,
                    contentDescription = null,
                    tint = AppColors.PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome Back!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Login to continue to RentMate",
                fontSize = 14.sp,
                color = AppColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Error Banner if present
            if (!activeError.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF2F2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Error",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = activeError,
                            fontSize = 13.sp,
                            color = Color(0xFF991B1B)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Success Banner if present
            if (!successMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFFDF5),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Success",
                            tint = AppColors.PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = successMessage,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF166534)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            AppTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                },
                label = "Email Address",
                placeholder = "Enter your email (e.g. aarav@rentmate.ai)",
                leadingIcon = Icons.Outlined.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                },
                label = "Password",
                placeholder = "Enter your password",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = !isPasswordVisible,
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Toggle password visibility",
                            tint = AppColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Forgot Password?",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.PrimaryGreen,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onForgotPasswordClick() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = AppColors.PrimaryGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                AppButton(
                    text = "Login",
                    onClick = {
                        if (email.isBlank()) {
                            localError = "Please enter your email address."
                        } else if (password.isBlank()) {
                            localError = "Please enter your password."
                        } else {
                            localError = null
                            onLoginClick(email, password)
                        }
                    }
                )

                if (shouldShowBiometric) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            val hostActivity = context.findFragmentActivity()
                            if (hostActivity == null) {
                                localError = "Unable to launch biometrics: FragmentActivity not attached."
                                return@OutlinedButton
                            }

                            val availability = BiometricHelper.checkBiometricAvailability(hostActivity)
                            if (availability !is BiometricStatus.Available) {
                                localError = when (availability) {
                                    is BiometricStatus.NotEnrolled -> "No fingerprint or face registered. Please enroll biometrics in your phone's Settings."
                                    is BiometricStatus.NoHardware -> "This device does not support biometric authentication."
                                    is BiometricStatus.HardwareUnavailable -> "Biometric hardware is temporarily unavailable."
                                    is BiometricStatus.SecurityUpdateRequired -> "Security update required for biometric authentication."
                                    else -> "Biometric authentication is not supported on this device."
                                }
                                return@OutlinedButton
                            }

                            if (!hasBiometricCredentials && TokenManager.getSavedUser() == null) {
                                localError = "Please sign in with your password once to link your fingerprint to your account."
                                return@OutlinedButton
                            }

                            localError = null
                            BiometricHelper.showBiometricPrompt(
                                activity = hostActivity,
                                title = "Unlock RentMate AI",
                                subtitle = "Touch the fingerprint sensor to sign in",
                                negativeButtonText = "Use Password",
                                onSuccess = {
                                    val restored = TokenManager.restoreBiometricSession()
                                    if (restored != null || TokenManager.getToken() != null) {
                                        localError = null
                                        onBiometricLoginClick?.invoke()
                                    } else {
                                        localError = "Session expired. Please sign in with your password."
                                    }
                                },
                                onError = { _, err ->
                                    localError = err.toString()
                                },
                                onCancelled = {
                                    localError = null
                                },
                                onFailed = {
                                    localError = "Fingerprint not recognized. Please try again or use your password."
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, AppColors.PrimaryGreen),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppColors.PrimaryGreen
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = "Fingerprint",
                            tint = AppColors.PrimaryGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sign in with Biometrics",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.PrimaryGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = AppColors.BorderLight
                )
                Text(
                    text = "  or continue with  ",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = AppColors.BorderLight
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            AppOutlinedButton(
                text = "Continue with Google",
                onClick = { /* Social login */ }
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppOutlinedButton(
                text = "Continue with Apple",
                onClick = { /* Social login */ }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don’t have an account? ",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
                Text(
                    text = "Sign Up",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.PrimaryGreen,
                    modifier = Modifier.clickable { onSignUpClick() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
