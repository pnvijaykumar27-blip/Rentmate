package com.smamove.rentmate.utils

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.smamove.rentmate.ui.theme.*

object AppColors {
    // Brand & Gradient Helpers (Mint Green + Emerald Green)
    val BrandGreen = RentMateLightPrimary
    val BrandGreenDark = RentMateLightOnPrimaryContainer
    val BrandMint = RentMateLightPrimaryContainer
    val SoftMintBackground = RentMateLightBackground
    val LightGreenSecondary = RentMateLightSecondary

    val IsLightTheme: Boolean
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.background == RentMateLightBackground

    val GradientTop: Color
        @Composable
        @ReadOnlyComposable
        get() = if (IsLightTheme) RentMateLightBackground else Color(0xFF121614)

    val GradientMiddle: Color
        @Composable
        @ReadOnlyComposable
        get() = if (IsLightTheme) RentMateLightSecondary else Color(0xFF17221D)

    val GradientBottom: Color
        @Composable
        @ReadOnlyComposable
        get() = if (IsLightTheme) RentMateLightBackground else Color(0xFF121614)

    val DecorativeShapeTint: Color
        @Composable
        @ReadOnlyComposable
        get() = if (IsLightTheme) RentMateLightPrimary.copy(alpha = 0.08f) else RentMateDarkPrimary.copy(alpha = 0.06f)

    // Theme-Aware Dynamic Getters backed by MaterialTheme.colorScheme
    val Primary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.primary

    val PrimaryGreen: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.primary

    val PrimaryGreenDark: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onPrimaryContainer

    val Secondary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.secondary

    val SecondaryMint: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.secondaryContainer

    val MintLight: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceVariant

    val MintBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.outline

    val Background: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.background

    val BackgroundWhite: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.background

    val Surface: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surface

    val SurfaceWhite: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surface

    val SurfaceLight: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceVariant

    val BorderLight: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.outline

    val CardBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.outline

    val InputBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceVariant

    // Typography
    val TextPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurface

    val TextSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurfaceVariant

    val TextMuted: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    val TextWhite: Color
        get() = Color(0xFFFFFFFF)

    // Status Badges (Optimized for both Light and Dark themes)
    val PaidText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFF057A52) else Color(0xFF4ADE9A)

    val PaidBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFFE8F8F1) else Color(0xFF1B2E26)

    val OverdueText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFFB45309) else Color(0xFFFBBF24)

    val OverdueBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFFFEF3C7) else Color(0xFF2E2415)

    val VacantText: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurfaceVariant

    val VacantBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceVariant

    val InProgressText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFF0369A1) else Color(0xFF38BDF8)

    val InProgressBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == RentMateLightBackground) Color(0xFFE0F2FE) else Color(0xFF132838)

    val ErrorRed: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.error

    val Error: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.error

    val ErrorBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.errorContainer

    val ErrorBg: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.errorContainer

    val ErrorBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)

    // Backward compatibility aliases
    val PrimaryDark: Color
        @Composable
        @ReadOnlyComposable
        get() = PrimaryGreenDark

    val LightGreenBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = SecondaryMint

    val LightGreenBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = MintBorder

    val BackgroundLight: Color
        @Composable
        @ReadOnlyComposable
        get() = SurfaceLight
}
