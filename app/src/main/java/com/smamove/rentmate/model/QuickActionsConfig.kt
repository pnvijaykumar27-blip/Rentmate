package com.smamove.rentmate.model

/**
 * User-configurable settings for the Tenant Dashboard Quick Actions section.
 * Allows tenants to customize visibility of individual quick action cards
 * or collapse the entire section according to their personal preference.
 */
data class QuickActionsConfig(
    val isVisible: Boolean = true,
    val showPayRent: Boolean = true,
    val showReceipts: Boolean = true,
    val showMaintenance: Boolean = true,
    val showChat: Boolean = true
) {
    val enabledCount: Int
        get() = (if (showPayRent) 1 else 0) +
                (if (showReceipts) 1 else 0) +
                (if (showMaintenance) 1 else 0) +
                (if (showChat) 1 else 0)

    val hasAnyEnabled: Boolean
        get() = isVisible && enabledCount > 0
}
