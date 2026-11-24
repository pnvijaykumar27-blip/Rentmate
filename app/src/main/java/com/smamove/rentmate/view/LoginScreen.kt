package com.smamove.rentmate.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
    onForgotPasswordClick: (() -> Unit)? = null,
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
    var rememberMe by remember { mutableStateOf(true) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    val activeError = errorMessage ?: localError

    Scaffold(
        containerColor = AppColors.BackgroundWhite
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Top Bar with Back Button and Brand Logo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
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
                            .background(
                                Brush.linearGradient(
                                    listOf(AppColors.PrimaryGreen, AppColors.PrimaryGreenDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RentMate",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AppColors.PrimaryGreen
                    ) {
                        Text(
                            text = "AI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Key Icon in Soft Mint Circle
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.SecondaryMint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VpnKey,
                    contentDescription = null,
                    tint = AppColors.PrimaryGreen,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Welcome Back!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Sign in to manage rentals, track payments & maintenance.",
                fontSize = 14.sp,
                color = AppColors.TextSecondary,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Error Banner
            AnimatedVisibility(visible = activeError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.ErrorBackground,
                    border = BorderStroke(1.dp, AppColors.ErrorRed.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = AppColors.ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = activeError ?: "",
                            color = AppColors.ErrorRed,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Success Banner
            AnimatedVisibility(visible = successMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.PaidBackground,
                    border = BorderStroke(1.dp, AppColors.MintBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = AppColors.PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = successMessage ?: "",
                            color = AppColors.PaidText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Email or Mobile Field
            AppTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                },
                label = "Email Address or Mobile",
                placeholder = "e.g. aarav@rentmate.ai or 9876543210",
                leadingIcon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            AppTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                },
                label = "Password",
                placeholder = "Enter your account password",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = !isPasswordVisible,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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

            Spacer(modifier = Modifier.height(12.dp))

            // Remember Me & Forgot Password Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Text(
                        text = "Remember me",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                }

                Text(
                    text = "Forgot Password?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.PrimaryGreen,
                    modifier = Modifier.clickable {
                        if (onForgotPasswordClick != null) {
                            onForgotPasswordClick()
                        } else {
                            showForgotPasswordDialog = true
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Green Login Button
            AppButton(
                text = "Sign In",
                onClick = {
                    if (email.isBlank()) {
                        localError = "Please enter your email or mobile number."
                    } else if (password.isBlank()) {
                        localError = "Please enter your password."
                    } else {
                        localError = null
                        onLoginClick(email, password)
                    }
                },
                isLoading = isLoading,
                backgroundColor = AppColors.PrimaryGreen
            )

            // Biometric Quick-Unlock Button
            if (shouldShowBiometric) {
                Spacer(modifier = Modifier.height(12.dp))
                AppOutlinedButton(
                    text = "Sign in with Biometrics",
                    icon = Icons.Outlined.Fingerprint,
                    onClick = {
                        val hostActivity = context.findFragmentActivity()
                        if (hostActivity == null) {
                            localError = "Unable to launch biometrics: Activity not attached."
                            return@AppOutlinedButton
                        }

                        val availability = BiometricHelper.checkBiometricAvailability(hostActivity)
                        if (availability !is BiometricStatus.Available) {
                            localError = when (availability) {
                                is BiometricStatus.NotEnrolled -> "No fingerprint or face registered. Please enroll biometrics in device Settings."
                                is BiometricStatus.NoHardware -> "This device does not support biometric authentication."
                                is BiometricStatus.HardwareUnavailable -> "Biometric hardware is temporarily unavailable."
                                else -> "Biometric authentication is not available."
                            }
                            return@AppOutlinedButton
                        }

                        BiometricHelper.showBiometricPrompt(
                            activity = hostActivity,
                            title = "RentMate Quick Unlock",
                            subtitle = "Verify fingerprint or face to sign in",
                            onSuccess = {
                                val restoredUser = TokenManager.restoreBiometricSession()
                                if (restoredUser != null) {
                                    onBiometricLoginClick?.invoke()
                                } else {
                                    localError = "Please sign in with password first to enroll biometric login."
                                }
                            },
                            onError = { _, errString ->
                                localError = errString.toString()
                            }
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Create Account Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account?",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Create Account",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.PrimaryGreen,
                    modifier = Modifier.clickable { onSignUpClick() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        var resetEmail by remember { mutableStateOf(email) }
        var resetSent by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(
                    text = "Reset Password",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.TextPrimary
                )
            },
            text = {
                Column {
                    if (!resetSent) {
                        Text(
                            text = "Enter your registered email address. We will verify your account and provide reset instructions.",
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        AppTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            label = "Registered Email",
                            placeholder = "name@example.com",
                            leadingIcon = Icons.Outlined.Email
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AppColors.PaidBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "If an account exists for $resetEmail, a password reset link has been dispatched. You may also contact your landlord or admin directly.",
                                fontSize = 13.sp,
                                color = AppColors.PaidText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!resetSent) {
                    Button(
                        onClick = {
                            if (resetEmail.isNotBlank()) {
                                resetSent = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Send Instructions", color = MaterialTheme.colorScheme.onPrimary)
                    }
                } else {
                    Button(
                        onClick = { showForgotPasswordDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Done", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }
}
