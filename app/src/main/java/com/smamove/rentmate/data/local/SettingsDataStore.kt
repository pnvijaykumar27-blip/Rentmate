package com.smamove.rentmate.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "rentmate_user_settings")

/**
 * Manages persistent user preferences using AndroidX DataStore Preferences.
 * Stores Dark Mode, Biometric Login state, and Notification options safely.
 */
class SettingsDataStore private constructor(private val context: Context) {

    companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("key_dark_mode")
        val KEY_BIOMETRIC_LOGIN = booleanPreferencesKey("key_biometric_login")
        val KEY_RENT_REMINDERS = booleanPreferencesKey("key_rent_reminders")
        val KEY_MAINTENANCE_UPDATES = booleanPreferencesKey("key_maintenance_updates")
        val KEY_MESSAGE_NOTIFICATIONS = booleanPreferencesKey("key_message_notifications")
        val KEY_PROFILE_PHOTO_URI = stringPreferencesKey("key_profile_photo_uri")
        fun getProfilePhotoUriKey(userId: String) = stringPreferencesKey("profile_photo_uri_${userId.ifBlank { "default" }}")

        @Volatile
        private var INSTANCE: SettingsDataStore? = null

        fun getInstance(context: Context): SettingsDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsDataStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val dataStore = context.settingsDataStore

    val isDarkMode: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[KEY_DARK_MODE] ?: false
        }

    val isBiometricEnabled: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[KEY_BIOMETRIC_LOGIN] ?: false
        }

    val rentReminders: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[KEY_RENT_REMINDERS] ?: true
        }

    val maintenanceUpdates: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[KEY_MAINTENANCE_UPDATES] ?: true
        }

    val messageNotifications: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[KEY_MESSAGE_NOTIFICATIONS] ?: true
        }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_BIOMETRIC_LOGIN] = enabled
        }
    }

    suspend fun setRentReminders(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_RENT_REMINDERS] = enabled
        }
    }

    suspend fun setMaintenanceUpdates(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_MAINTENANCE_UPDATES] = enabled
        }
    }

    suspend fun setMessageNotifications(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_MESSAGE_NOTIFICATIONS] = enabled
        }
    }

    fun getProfilePhotoUri(userId: String = ""): Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[getProfilePhotoUriKey(userId)] ?: preferences[KEY_PROFILE_PHOTO_URI]
        }

    suspend fun setProfilePhotoUri(uriString: String?, userId: String = "") {
        dataStore.edit { preferences ->
            val key = getProfilePhotoUriKey(userId)
            if (uriString.isNullOrBlank()) {
                preferences.remove(key)
                if (userId.isBlank() || userId == "default") {
                    preferences.remove(KEY_PROFILE_PHOTO_URI)
                }
            } else {
                preferences[key] = uriString
                preferences[KEY_PROFILE_PHOTO_URI] = uriString
            }
        }
    }
}
