package com.smamove.rentmate.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun SignUpScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSignUpClick: (String, String, String, String, UserRole) -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.TENANT) }
    var isTermsAccepted by remember { mutableStateOf(true) }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }
    val activeError = errorMessage ?: localError

    // Mobile Number Validation Rules
    // 1. Numeric digits only (0–9)
    // 2. Exactly 10 digits
    val isPhoneValid = phone.length == 10 && phone.all { it.isDigit() }
    val isPhoneTouched = phone.isNotEmpty()

    // Password Validation Rules
    // 1. Minimum 8 characters
    // 2. At least one uppercase letter (A-Z)
    // 3. At least one lowercase letter (a-z)
    // 4. At least one numeric digit (0-9)
    // 5. At least one special character (!@#$%^&*...)
    val hasMinLength = password.length >= 8
    val hasUppercase = password.any { it.isUpperCase() }
    val hasLowercase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = hasMinLength && hasUppercase && hasLowercase && hasDigit && hasSpecialChar

    val passwordsMatch = confirmPassword.isNotEmpty() && confirmPassword == password
    val isConfirmTouched = confirmPassword.isNotEmpty()

    // General Form Validation
    val isNameValid = fullName.trim().length >= 2
    val isEmailValid = email.trim().isNotBlank() && email.contains("@") && email.contains(".")
    val isFormValid = isNameValid && isEmailValid && isPhoneValid && isPasswordValid && passwordsMatch && isTermsAccepted

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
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
                        text = "RentMate AI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Create your account",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sign up with verified mobile and secure credentials.",
                fontSize = 14.sp,
                color = AppColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Error Banner if present
            if (!activeError.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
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

            // 1. Full Name
            CustomFormField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    localError = null
                },
                label = "Full Name",
                placeholder = "Enter your full name",
                leadingIcon = Icons.Outlined.Person
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Email Address
            CustomFormField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                },
                label = "Email Address",
                placeholder = "e.g. aditya@rentmate.ai",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Mobile Number (Strict 10 digits validation)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Mobile Number (10 Digits)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        // Strip +91 country code if pasted/typed, accept only digits, max 10
                        var raw = input.trim()
                        if (raw.startsWith("+91")) {
                            raw = raw.removePrefix("+91").trim()
                        }
                        var digitsOnly = raw.filter { it.isDigit() }
                        if (digitsOnly.startsWith("91") && digitsOnly.length > 10) {
                            digitsOnly = digitsOnly.removePrefix("91")
                        }
                        if (digitsOnly.length <= 10) {
                            phone = digitsOnly
                            localError = null
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Enter 10-digit mobile number",
                            color = AppColors.TextMuted,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = if (isPhoneValid) AppColors.PrimaryGreen else AppColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+91",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }
                    },
                    trailingIcon = {
                        if (isPhoneValid) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Valid Mobile Number",
                                tint = AppColors.PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isPhoneTouched) {
                            Text(
                                text = "${phone.length}/10",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (phone.length == 10) AppColors.PrimaryGreen else Color(0xFFD97706),
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = isPhoneTouched && !isPhoneValid,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AppColors.InputBackground,
                        unfocusedContainerColor = AppColors.InputBackground,
                        focusedBorderColor = AppColors.PrimaryGreen,
                        unfocusedBorderColor = AppColors.BorderLight,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary,
                        errorBorderColor = Color(0xFFF87171)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Mobile number feedback status
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            !isPhoneTouched -> "Numeric digits only (0–9). Exactly 10 digits."
                            phone.length < 10 -> "Incomplete: ${10 - phone.length} more digit(s) required."
                            isPhoneValid -> "Verified 10-digit mobile number format."
                            else -> "Invalid mobile number format."
                        },
                        fontSize = 11.sp,
                        color = when {
                            isPhoneValid -> AppColors.PrimaryGreen
                            phone.length < 10 && isPhoneTouched -> Color(0xFFD97706)
                            else -> AppColors.TextMuted
                        },
                        fontWeight = if (isPhoneValid) FontWeight.SemiBold else FontWeight.Normal
                    )

                    Text(
                        text = "${phone.length}/10",
                        fontSize = 11.sp,
                        color = if (isPhoneValid) AppColors.PrimaryGreen else AppColors.TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Password Field with Visibility Toggle
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Password",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                    },
                    placeholder = {
                        Text(
                            text = "Create a secure password",
                            color = AppColors.TextMuted,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (isPasswordValid) AppColors.PrimaryGreen else AppColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                tint = AppColors.TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AppColors.InputBackground,
                        unfocusedContainerColor = AppColors.InputBackground,
                        focusedBorderColor = if (isPasswordValid) AppColors.PrimaryGreen else Color(0xFFD1D5DB),
                        unfocusedBorderColor = if (isPasswordValid) Color(0xFFBBF7D0) else AppColors.BorderLight,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Live Password Requirements Card
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isPasswordValid) Color(0xFFEFFDF5) else Color(0xFFF9FAFB),
                border = BorderStroke(1.dp, if (isPasswordValid) Color(0xFFBBF7D0) else AppColors.BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Password Requirements",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPasswordValid) AppColors.PrimaryGreen else AppColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    PasswordRequirementCheck(
                        label = "Minimum 8 characters",
                        isSatisfied = hasMinLength
                    )
                    PasswordRequirementCheck(
                        label = "At least one uppercase letter (A–Z)",
                        isSatisfied = hasUppercase
                    )
                    PasswordRequirementCheck(
                        label = "At least one lowercase letter (a–z)",
                        isSatisfied = hasLowercase
                    )
                    PasswordRequirementCheck(
                        label = "At least one numeric digit (0–9)",
                        isSatisfied = hasDigit
                    )
                    PasswordRequirementCheck(
                        label = "At least one special character (!@#$%^&*...)",
                        isSatisfied = hasSpecialChar
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Confirm Password Field with Visibility Toggle
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Confirm Password",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        localError = null
                    },
                    placeholder = {
                        Text(
                            text = "Re-enter your password",
                            color = AppColors.TextMuted,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (passwordsMatch) AppColors.PrimaryGreen else AppColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                            Icon(
                                imageVector = if (isConfirmPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (isConfirmPasswordVisible) "Hide password" else "Show password",
                                tint = AppColors.TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = isConfirmTouched && !passwordsMatch,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AppColors.InputBackground,
                        unfocusedContainerColor = AppColors.InputBackground,
                        focusedBorderColor = if (passwordsMatch) AppColors.PrimaryGreen else Color(0xFFD1D5DB),
                        unfocusedBorderColor = if (passwordsMatch) Color(0xFFBBF7D0) else AppColors.BorderLight,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary,
                        errorBorderColor = Color(0xFFF87171)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Match status feedback
                if (isConfirmTouched) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (passwordsMatch) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                            contentDescription = null,
                            tint = if (passwordsMatch) AppColors.PrimaryGreen else Color(0xFFDC2626),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (passwordsMatch) "Passwords match ✓" else "Passwords do not match",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (passwordsMatch) AppColors.PrimaryGreen else Color(0xFFDC2626)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Select Role Header & Options
            Text(
                text = "Select Account Role",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tenant Choice
                val isTenant = selectedRole == UserRole.TENANT
                Surface(
                    onClick = { selectedRole = UserRole.TENANT },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isTenant) Color(0xFFEFFDF5) else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isTenant) AppColors.PrimaryGreen else AppColors.BorderLight
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = if (isTenant) AppColors.PrimaryGreen else AppColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tenant",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isTenant) AppColors.PrimaryGreen else AppColors.TextSecondary
                        )
                        if (isTenant) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = AppColors.PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Landlord Choice
                val isLandlord = selectedRole == UserRole.LANDLORD
                Surface(
                    onClick = { selectedRole = UserRole.LANDLORD },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLandlord) Color(0xFFEFFDF5) else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isLandlord) AppColors.PrimaryGreen else AppColors.BorderLight
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apartment,
                            contentDescription = null,
                            tint = if (isLandlord) AppColors.PrimaryGreen else AppColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Landlord",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLandlord) AppColors.PrimaryGreen else AppColors.TextSecondary
                        )
                        if (isLandlord) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = AppColors.PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Terms Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isTermsAccepted,
                    onCheckedChange = { isTermsAccepted = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = AppColors.PrimaryGreen
                    )
                )
                Text(
                    text = "I agree to the ",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Text(
                    text = "Terms & Conditions",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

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
                    text = if (isFormValid) "Create Account" else "Complete Required Fields",
                    enabled = isFormValid,
                    onClick = {
                        val cleanName = fullName.trim()
                        val cleanEmail = email.trim()
                        var cleanPhone = phone.trim().filter { it.isDigit() }
                        if (cleanPhone.startsWith("91") && cleanPhone.length == 12) {
                            cleanPhone = cleanPhone.substring(2)
                        }
                        if (cleanPhone.startsWith("+91")) {
                            cleanPhone = cleanPhone.removePrefix("+91")
                        }

                        if (!isNameValid) {
                            localError = "Please enter your full name."
                        } else if (!isEmailValid) {
                            localError = "Please enter a valid email address."
                        } else if (!isPhoneValid) {
                            localError = "Mobile number must be exactly 10 numeric digits."
                        } else if (!isPasswordValid) {
                            localError = "Password does not satisfy all complexity requirements."
                        } else if (!passwordsMatch) {
                            localError = "Passwords do not match."
                        } else if (!isTermsAccepted) {
                            localError = "Please agree to the Terms & Conditions."
                        } else {
                            localError = null
                            onSignUpClick(cleanName, cleanEmail, cleanPhone, password, selectedRole)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
                Text(
                    text = "Login",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.PrimaryGreen,
                    modifier = Modifier.clickable { onLoginClick() }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CustomFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = AppColors.TextMuted,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = AppColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AppColors.InputBackground,
                unfocusedContainerColor = AppColors.InputBackground,
                focusedBorderColor = AppColors.PrimaryGreen,
                unfocusedBorderColor = AppColors.BorderLight,
                focusedTextColor = AppColors.TextPrimary,
                unfocusedTextColor = AppColors.TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PasswordRequirementCheck(
    label: String,
    isSatisfied: Boolean
) {
    val textColor by animateColorAsState(
        targetValue = if (isSatisfied) AppColors.PrimaryGreen else AppColors.TextSecondary,
        label = "color"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (isSatisfied) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isSatisfied) AppColors.PrimaryGreen else AppColors.TextMuted,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = textColor,
            fontWeight = if (isSatisfied) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
