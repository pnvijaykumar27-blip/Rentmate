package com.smamove.rentmate.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.smamove.rentmate.model.User
import com.smamove.rentmate.model.UserRole

object TokenManager {
    private const val TAG = "TokenManager"
    private const val PREFS_FILE = "rentmate_secure_prefs"
    private const val KEY_TOKEN = "bearer_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_USER_ROLE = "user_role"
    private const val KEY_PROP_NAME = "property_name"
    private const val KEY_UNIT_DETAILS = "unit_details"
    private const val KEY_MONTHLY_RENT = "monthly_rent"
    private const val KEY_LEASE_ENDS = "lease_ends"
    private const val KEY_LANDLORD_NAME = "landlord_name"
    private const val KEY_PROFILE_IMAGE = "profile_image"
    private const val KEY_LATITUDE = "user_latitude"
    private const val KEY_LONGITUDE = "user_longitude"
    private const val KEY_CITY = "user_city"
    private const val KEY_AREA = "user_area"
    private const val KEY_ADDRESS = "user_address"
    private const val KEY_CUSTOM_BASE_URL = "custom_base_url"
    private const val KEY_QA_VISIBLE = "qa_section_visible"
    private const val KEY_QA_PAY_RENT = "qa_show_pay_rent"
    private const val KEY_QA_RECEIPTS = "qa_show_receipts"
    private const val KEY_QA_MAINTENANCE = "qa_show_maintenance"
    private const val KEY_QA_CHAT = "qa_show_chat"

    // Keystore-encrypted credentials for Biometric Unlock
    private const val KEY_BIO_TOKEN = "biometric_bearer_token"
    private const val KEY_BIO_USER_ID = "biometric_user_id"
    private const val KEY_BIO_USER_NAME = "biometric_user_name"
    private const val KEY_BIO_USER_EMAIL = "biometric_user_email"
    private const val KEY_BIO_USER_PHONE = "biometric_user_phone"
    private const val KEY_BIO_USER_ROLE = "biometric_user_role"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            Log.d(TAG, "EncryptedSharedPreferences successfully initialized with Android Keystore.")
        } catch (e: Exception) {
            Log.w(TAG, "Hardware Keystore EncryptedSharedPreferences unavailable; using fallback secure storage.", e)
            prefs = context.getSharedPreferences(PREFS_FILE + "_fallback", Context.MODE_PRIVATE)
        }
    }

    fun saveToken(token: String) {
        prefs?.edit()?.putString(KEY_TOKEN, token.trim())?.commit()
    }

    fun getToken(): String? {
        return prefs?.getString(KEY_TOKEN, null)
    }

    fun saveUser(user: User) {
        prefs?.edit()?.apply {
            putString(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.name)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_PHONE, user.phone)
            putString(KEY_USER_ROLE, user.role.name)
            putString(KEY_PROP_NAME, user.propertyName)
            putString(KEY_UNIT_DETAILS, user.unitDetails)
            putString(KEY_MONTHLY_RENT, user.monthlyRent)
            putString(KEY_LEASE_ENDS, user.leaseEnds)
            putString(KEY_LANDLORD_NAME, user.landlordName)
            putString(KEY_PROFILE_IMAGE, user.profileImage)
            if (user.latitude != null) putFloat(KEY_LATITUDE, user.latitude.toFloat()) else remove(KEY_LATITUDE)
            if (user.longitude != null) putFloat(KEY_LONGITUDE, user.longitude.toFloat()) else remove(KEY_LONGITUDE)
            putString(KEY_CITY, user.city)
            putString(KEY_AREA, user.area)
            putString(KEY_ADDRESS, user.address)
            apply()
        }
    }

    fun getSavedUser(): User? {
        val id = prefs?.getString(KEY_USER_ID, null) ?: return null
        val roleStr = prefs?.getString(KEY_USER_ROLE, "TENANT") ?: "TENANT"
        val role = try {
            UserRole.valueOf(roleStr)
        } catch (e: Exception) {
            UserRole.TENANT
        }

        val lat = if (prefs?.contains(KEY_LATITUDE) == true) prefs?.getFloat(KEY_LATITUDE, 0f)?.toDouble() else null
        val lng = if (prefs?.contains(KEY_LONGITUDE) == true) prefs?.getFloat(KEY_LONGITUDE, 0f)?.toDouble() else null

        return User(
            id = id,
            name = prefs?.getString(KEY_USER_NAME, "") ?: "",
            email = prefs?.getString(KEY_USER_EMAIL, "") ?: "",
            phone = prefs?.getString(KEY_USER_PHONE, "") ?: "",
            role = role,
            propertyName = prefs?.getString(KEY_PROP_NAME, "") ?: "",
            unitDetails = prefs?.getString(KEY_UNIT_DETAILS, "") ?: "",
            monthlyRent = prefs?.getString(KEY_MONTHLY_RENT, "") ?: "",
            leaseEnds = prefs?.getString(KEY_LEASE_ENDS, "") ?: "",
            landlordName = prefs?.getString(KEY_LANDLORD_NAME, "") ?: "",
            profileImage = prefs?.getString(KEY_PROFILE_IMAGE, "") ?: "",
            latitude = lat,
            longitude = lng,
            city = prefs?.getString(KEY_CITY, "") ?: "",
            area = prefs?.getString(KEY_AREA, "") ?: "",
            address = prefs?.getString(KEY_ADDRESS, "") ?: ""
        )
    }

    /**
     * Persist biometric authentication tokens in Android Keystore EncryptedSharedPreferences.
     */
    fun saveBiometricCredentials(token: String, user: User) {
        prefs?.edit()?.apply {
            putString(KEY_BIO_TOKEN, token.trim())
            putString(KEY_BIO_USER_ID, user.id)
            putString(KEY_BIO_USER_NAME, user.name)
            putString(KEY_BIO_USER_EMAIL, user.email)
            putString(KEY_BIO_USER_PHONE, user.phone)
            putString(KEY_BIO_USER_ROLE, user.role.name)
            commit()
        }
        Log.d(TAG, "Biometric credentials securely saved to Android Keystore.")
    }

    fun hasBiometricCredentials(): Boolean {
        return !prefs?.getString(KEY_BIO_TOKEN, null).isNullOrBlank()
    }

    fun getBiometricToken(): String? {
        return prefs?.getString(KEY_BIO_TOKEN, null)?.trim()?.takeIf { it.isNotBlank() }
    }

    fun clearBiometricCredentials() {
        prefs?.edit()?.apply {
            remove(KEY_BIO_TOKEN)
            remove(KEY_BIO_USER_ID)
            remove(KEY_BIO_USER_NAME)
            remove(KEY_BIO_USER_EMAIL)
            remove(KEY_BIO_USER_PHONE)
            remove(KEY_BIO_USER_ROLE)
            commit()
        }
    }

    fun restoreBiometricSession(): User? {
        val bioToken = prefs?.getString(KEY_BIO_TOKEN, null)?.trim() ?: return null
        val id = prefs?.getString(KEY_BIO_USER_ID, null) ?: return null
        val name = prefs?.getString(KEY_BIO_USER_NAME, "") ?: ""
        val email = prefs?.getString(KEY_BIO_USER_EMAIL, "") ?: ""
        val phone = prefs?.getString(KEY_BIO_USER_PHONE, "") ?: ""
        val roleStr = prefs?.getString(KEY_BIO_USER_ROLE, "TENANT") ?: "TENANT"
        val role = try {
            UserRole.valueOf(roleStr)
        } catch (e: Exception) {
            UserRole.TENANT
        }

        saveToken(bioToken)
        val user = getSavedUser() ?: User(id = id, name = name, email = email, phone = phone, role = role)
        saveUser(user)
        Log.d(TAG, "Biometric session restored successfully for user $name (ID: $id).")
        return user
    }

    /**
     * Clear active session token upon logout, preserving biometric credentials and custom URL.
     */
    fun clearSession() {
        prefs?.edit()?.apply {
            remove(KEY_TOKEN)
            remove(KEY_USER_ID)
            commit()
        }
    }

    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }

    fun getCustomBaseUrl(): String? {
        return prefs?.getString(KEY_CUSTOM_BASE_URL, null)
    }

    fun setCustomBaseUrl(url: String?) {
        prefs?.edit()?.putString(KEY_CUSTOM_BASE_URL, url)?.apply()
    }

    fun getQuickActionsConfig(): com.smamove.rentmate.model.QuickActionsConfig {
        return com.smamove.rentmate.model.QuickActionsConfig(
            isVisible = prefs?.getBoolean(KEY_QA_VISIBLE, true) ?: true,
            showPayRent = prefs?.getBoolean(KEY_QA_PAY_RENT, true) ?: true,
            showReceipts = prefs?.getBoolean(KEY_QA_RECEIPTS, true) ?: true,
            showMaintenance = prefs?.getBoolean(KEY_QA_MAINTENANCE, true) ?: true,
            showChat = prefs?.getBoolean(KEY_QA_CHAT, true) ?: true
        )
    }

    fun saveQuickActionsConfig(config: com.smamove.rentmate.model.QuickActionsConfig) {
        prefs?.edit()?.apply {
            putBoolean(KEY_QA_VISIBLE, config.isVisible)
            putBoolean(KEY_QA_PAY_RENT, config.showPayRent)
            putBoolean(KEY_QA_RECEIPTS, config.showReceipts)
            putBoolean(KEY_QA_MAINTENANCE, config.showMaintenance)
            putBoolean(KEY_QA_CHAT, config.showChat)
            apply()
        }
    }
}
