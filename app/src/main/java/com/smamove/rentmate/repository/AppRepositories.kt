package com.smamove.rentmate.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.gson.Gson
import com.smamove.rentmate.data.local.SettingsDataStore
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.data.remote.dto.*
import com.smamove.rentmate.model.*
import com.smamove.rentmate.utils.ImageHelper
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "AppRepositories"

object AuthRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _currentUser = MutableStateFlow(User())
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _profileImageState = MutableStateFlow<String>("")
    val profileImageState: StateFlow<String> = _profileImageState.asStateFlow()

    fun initSession(context: Context) {
        TokenManager.init(context)
        val savedUser = TokenManager.getSavedUser()
        val token = TokenManager.getToken()
        if (savedUser != null) {
            val localPath = ImageHelper.getLocalProfilePhotoPath(context, savedUser.id)
            val effectivePhoto = if (!localPath.isNullOrBlank() && java.io.File(localPath).exists()) {
                localPath
            } else {
                savedUser.profileImage
            }
            val restored = savedUser.copy(profileImage = effectivePhoto)
            _currentUser.value = restored
            _profileImageState.value = effectivePhoto
            if (!token.isNullOrBlank()) {
                scope.launch {
                    refreshProfile()
                    loadAllLiveUserData()
                }
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun setRole(role: UserRole) {
        _currentUser.value = _currentUser.value.copy(role = role)
    }

    suspend fun loginAsync(email: String, password: String, role: String? = null): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val cleanIdentifier = email.trim()
                val response = ApiClient.apiService.login(
                    LoginRequest(
                        email = cleanIdentifier,
                        password = password,
                        role = role
                    )
                )

                if (response.isSuccessful && response.body()?.status == "success") {
                    val authData = response.body()?.data
                    val token = authData?.token ?: ""
                    val u = authData?.user ?: throw Exception("Invalid server response: missing user data")

                    TokenManager.saveToken(token)

                    val role = if (u.role.equals("landlord", ignoreCase = true)) UserRole.LANDLORD else UserRole.TENANT
                    val updatedUser = User(
                        id = u.id,
                        name = u.name,
                        email = u.email,
                        phone = u.phone,
                        role = role,
                        propertyName = u.propertyName ?: "",
                        unitDetails = u.unitDetails ?: "",
                        monthlyRent = u.monthlyRent ?: "₹0",
                        leaseEnds = u.leaseEnds ?: "",
                        landlordName = u.landlordName ?: "",
                        profileImage = u.profileImage ?: "",
                        latitude = u.latitude,
                        longitude = u.longitude,
                        city = u.city ?: "",
                        area = u.area ?: "",
                        address = u.address ?: ""
                    )

                    TokenManager.saveUser(updatedUser)
                    TokenManager.saveBiometricCredentials(token, updatedUser)
                    _currentUser.value = updatedUser
                    _profileImageState.value = updatedUser.profileImage
                    _isLoading.value = false
                    _successMessage.value = "Welcome back, ${u.name}!"

                    // Refresh all related live data
                    loadAllLiveUserData()

                    Result.success(updatedUser)
                } else {
                    val rawError = try {
                        response.errorBody()?.string()
                    } catch (e: Exception) {
                        null
                    }
                    val serverMsg = try {
                        if (!rawError.isNullOrBlank()) {
                            val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                            parsed?.message
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                    val errMsg = serverMsg ?: "Invalid email or password. Please try again."
                    _errorMessage.value = errMsg
                    _isLoading.value = false
                    Result.failure(Exception(errMsg))
                }
            } catch (e: Exception) {
                val errMsg = "Connection failed (${e.localizedMessage ?: "Unknown error"}). Ensure PHP server is running at ${ApiClient.getBaseUrl()}"
                Log.e(TAG, "Login exception: $errMsg", e)
                _errorMessage.value = errMsg
                _isLoading.value = false
                Result.failure(Exception(errMsg))
            }
        }
    }

    suspend fun signUpAsync(
        name: String,
        email: String,
        phone: String,
        role: UserRole,
        password: String
    ): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val cleanEmail = email.trim().lowercase()
                val cleanName = name.trim()
                // Ensure strictly 10-digit mobile without country code (+91)
                var cleanPhone = phone.trim().filter { it.isDigit() }
                if (cleanPhone.startsWith("91") && cleanPhone.length == 12) {
                    cleanPhone = cleanPhone.substring(2)
                }
                if (cleanPhone.startsWith("+91")) {
                    cleanPhone = cleanPhone.removePrefix("+91")
                }

                val response = ApiClient.apiService.register(
                    RegisterRequest(
                        name = cleanName,
                        email = cleanEmail,
                        phone = cleanPhone,
                        password = password,
                        role = role.name.lowercase()
                    )
                )

                if (response.isSuccessful && response.body()?.status == "success") {
                    val authData = response.body()?.data
                    val token = authData?.token ?: ""
                    val u = authData?.user ?: throw Exception("Invalid registration response: missing user data")

                    val createdUser = User(
                        id = u.id,
                        name = u.name,
                        email = u.email,
                        phone = u.phone,
                        role = role,
                        propertyName = u.propertyName ?: "",
                        unitDetails = u.unitDetails ?: "",
                        monthlyRent = u.monthlyRent ?: "₹0",
                        leaseEnds = u.leaseEnds ?: "",
                        landlordName = u.landlordName ?: "",
                        profileImage = u.profileImage ?: "",
                        latitude = u.latitude,
                        longitude = u.longitude,
                        city = u.city ?: "",
                        area = u.area ?: "",
                        address = u.address ?: ""
                    )

                    _isLoading.value = false
                    _errorMessage.value = null
                    _successMessage.value = "Registration successful! Please log in with your credentials."

                    Result.success(createdUser)
                } else {
                    val rawError = try {
                        response.errorBody()?.string()
                    } catch (e: Exception) {
                        null
                    }
                    val serverMsg = try {
                        if (!rawError.isNullOrBlank()) {
                            val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                            parsed?.message
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                    val code = response.code()
                    val errMsg = serverMsg?.takeIf { it.isNotBlank() } ?: when (code) {
                        400 -> "Invalid registration data. Please verify all required fields."
                        404 -> "Registration endpoint not found (404) at ${ApiClient.getBaseUrl()}auth/register.php"
                        405 -> "HTTP Method Not Allowed (405). The server requires a POST request."
                        409 -> "An account with this email address or mobile number already exists."
                        422 -> "Registration validation failed. Please check the entered details."
                        500, 502, 503 -> "Server error ($code). Please ensure PHP backend is running."
                        else -> "Registration failed (HTTP $code: ${response.message().ifBlank { "Server error" }})."
                    }
                    Log.e(TAG, "Registration failed [HTTP $code]: $errMsg (raw: $rawError)")
                    _errorMessage.value = errMsg
                    _isLoading.value = false
                    Result.failure(Exception(errMsg))
                }
            } catch (e: Exception) {
                val detail = when {
                    !e.message.isNullOrBlank() -> e.message!!
                    !e.localizedMessage.isNullOrBlank() -> e.localizedMessage!!
                    e.cause != null && !e.cause?.message.isNullOrBlank() -> e.cause!!.message!!
                    else -> e.javaClass.simpleName.ifBlank { "Network connection error" }
                }
                val errMsg = "Connection failed ($detail). Check that PHP server is running at ${ApiClient.getBaseUrl()}"
                Log.e(TAG, "Registration exception: $errMsg", e)
                _errorMessage.value = errMsg
                _isLoading.value = false
                Result.failure(Exception(errMsg))
            }
        }
    }

    suspend fun refreshProfile() {
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.getProfile()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val u = response.body()?.data?.user
                    if (u != null) {
                        val refreshed = _currentUser.value.copy(
                            id = u.id,
                            name = u.name,
                            email = u.email,
                            phone = u.phone,
                            role = if (u.role.equals("landlord", ignoreCase = true)) UserRole.LANDLORD else UserRole.TENANT,
                            propertyName = u.propertyName ?: _currentUser.value.propertyName,
                            unitDetails = u.unitDetails ?: _currentUser.value.unitDetails,
                            monthlyRent = u.monthlyRent ?: _currentUser.value.monthlyRent,
                            leaseEnds = u.leaseEnds ?: _currentUser.value.leaseEnds,
                            landlordName = u.landlordName ?: _currentUser.value.landlordName,
                            profileImage = u.profileImage ?: "",
                            latitude = u.latitude ?: _currentUser.value.latitude,
                            longitude = u.longitude ?: _currentUser.value.longitude,
                            city = u.city ?: _currentUser.value.city,
                            area = u.area ?: _currentUser.value.area,
                            address = u.address ?: _currentUser.value.address
                        )
                        _currentUser.value = refreshed
                        _profileImageState.value = refreshed.profileImage
                        TokenManager.saveUser(refreshed)
                    }
                } else if (response.code() == 401) {
                    Log.w(TAG, "Stored session token is invalid or revoked (401). Clearing session.")
                    TokenManager.clearSession()
                    _currentUser.value = User()
                    _profileImageState.value = ""
                    PropertyRepository.clear()
                    TenantRepository.clear()
                    PaymentRepository.clear()
                    MaintenanceRepository.clear()
                    ChatRepository.clear()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to refresh profile from database", e)
            }
        }
    }

    suspend fun validateAndRestoreBiometricSession(): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val bioToken = TokenManager.getBiometricToken()
                if (bioToken.isNullOrBlank()) {
                    _isLoading.value = false
                    return@withContext Result.failure(
                        Exception("Please sign in with password first to enroll biometric login.")
                    )
                }

                val response = ApiClient.apiService.getProfileWithToken("Bearer $bioToken")
                if (response.isSuccessful && response.body()?.status == "success") {
                    val u = response.body()?.data?.user
                        ?: throw Exception("Invalid server response: missing user profile")

                    TokenManager.saveToken(bioToken)
                    val role = if (u.role.equals("landlord", ignoreCase = true)) UserRole.LANDLORD else UserRole.TENANT
                    val restoredUser = User(
                        id = u.id,
                        name = u.name,
                        email = u.email,
                        phone = u.phone,
                        role = role,
                        propertyName = u.propertyName ?: "",
                        unitDetails = u.unitDetails ?: "",
                        monthlyRent = u.monthlyRent ?: "₹0",
                        leaseEnds = u.leaseEnds ?: "",
                        landlordName = u.landlordName ?: "",
                        profileImage = u.profileImage ?: "",
                        latitude = u.latitude,
                        longitude = u.longitude,
                        city = u.city ?: "",
                        area = u.area ?: "",
                        address = u.address ?: ""
                    )
                    _currentUser.value = restoredUser
                    _profileImageState.value = restoredUser.profileImage
                    TokenManager.saveUser(restoredUser)
                    loadAllLiveUserData()
                    _isLoading.value = false
                    Result.success(restoredUser)
                } else if (response.code() == 401) {
                    TokenManager.clearBiometricCredentials()
                    TokenManager.clearSession()
                    _isLoading.value = false
                    val msg = "Your previous session expired or was revoked. Please sign in with your password."
                    _errorMessage.value = msg
                    Result.failure(Exception(msg))
                } else {
                    _isLoading.value = false
                    val msg = "Unable to verify biometric session (HTTP ${response.code()}). Please sign in with your password."
                    _errorMessage.value = msg
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                _isLoading.value = false
                val msg = e.localizedMessage ?: "Failed to verify biometric session. Please sign in with your password."
                _errorMessage.value = msg
                Result.failure(Exception(msg))
            }
        }
    }

    /**
     * Persistently saves a selected photo into app internal storage (filesDir),
     * saves absolute path to DataStore & StateFlow, and synchronizes with backend.
     */
    suspend fun setLocalProfilePhoto(context: Context, uri: Uri?, userId: String): Result<String> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                if (uri == null) {
                    _isLoading.value = false
                    val ex = IllegalArgumentException("Selected image URI is null")
                    _errorMessage.value = ex.localizedMessage
                    return@withContext Result.failure(ex)
                }

                // 1. Copy stream safely into context.filesDir using FileOutputStream
                val saveResult = ImageHelper.saveProfilePhotoLocally(context, uri, userId)
                if (saveResult.isFailure) {
                    val ex = saveResult.exceptionOrNull() ?: java.io.IOException("Failed to save selected photo to local storage.")
                    _isLoading.value = false
                    _errorMessage.value = ex.localizedMessage
                    return@withContext Result.failure(ex)
                }

                val absolutePath = saveResult.getOrThrow()

                // 2. Persist absolute path to SettingsDataStore
                SettingsDataStore.getInstance(context).setProfilePhotoUri(absolutePath, userId)

                // 3. Update User & StateFlow immediately for instant UI update across screens
                val updatedUser = _currentUser.value.copy(profileImage = absolutePath)
                _currentUser.value = updatedUser
                _profileImageState.value = absolutePath
                TokenManager.saveUser(updatedUser)
                _isLoading.value = false

                // 4. Asynchronously upload to backend if authenticated
                scope.launch(Dispatchers.IO) {
                    try {
                        val file = java.io.File(absolutePath)
                        if (file.exists() && file.length() > 0L) {
                            val part = ImageHelper.fileToMultipart(file, "photo")
                                ?: ImageHelper.compressAndCreateMultipart(context, Uri.fromFile(file), "photo", "profile")
                            if (part != null) {
                                val response = ApiClient.apiService.uploadProfilePhotoMultipart(part)
                                if (response.isSuccessful && response.body()?.status == "success") {
                                    val serverPath = response.body()?.data?.profileImage
                                    Log.d(TAG, "Profile photo synchronized with backend MySQL: $serverPath")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Backend photo upload deferred or failed: ${e.message}")
                    }
                }

                Result.success(absolutePath)
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "Failed to update profile photo: ${e.localizedMessage}"
                Result.failure(e)
            }
        }
    }

    /**
     * Removes the profile photo locally from disk and DataStore, and synchronizes with backend.
     */
    suspend fun removeProfilePhoto(context: Context, userId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // 1. Delete local persistent file
                ImageHelper.deleteLocalProfilePhoto(context, userId)

                // 2. Clear from SettingsDataStore
                SettingsDataStore.getInstance(context).setProfilePhotoUri(null, userId)

                // 3. Update User & StateFlow
                val updatedUser = _currentUser.value.copy(profileImage = "")
                _currentUser.value = updatedUser
                _profileImageState.value = ""
                TokenManager.saveUser(updatedUser)
                _isLoading.value = false

                // 4. Call backend removal API
                scope.launch(Dispatchers.IO) {
                    try {
                        ApiClient.apiService.removeProfilePhoto(RemovePhotoRequest())
                    } catch (e: Exception) {
                        Log.w(TAG, "Backend photo removal deferred: ${e.message}")
                    }
                }

                Result.success(true)
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "Failed to remove photo: ${e.localizedMessage}"
                Result.failure(e)
            }
        }
    }

    suspend fun uploadProfilePhoto(photoPart: okhttp3.MultipartBody.Part): Result<String> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val response = ApiClient.apiService.uploadProfilePhotoMultipart(photoPart)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val path = response.body()?.data?.profileImage ?: ""
                    val updated = _currentUser.value.copy(profileImage = path)
                    _currentUser.value = updated
                    _profileImageState.value = path
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Profile photo updated successfully!"
                    Result.success(path)
                } else {
                    val rawError = try { response.errorBody()?.string() } catch (e: Exception) { null }
                    val serverMsg = try {
                        if (!rawError.isNullOrBlank()) {
                            val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                            parsed?.message
                        } else null
                    } catch (e: Exception) { null }
                    val msg = serverMsg ?: response.body()?.message ?: "Failed to upload profile photo."
                    _errorMessage.value = msg
                    _isLoading.value = false
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                val msg = "Photo upload failed: ${e.localizedMessage ?: "Network error"}"
                Log.e(TAG, msg, e)
                _errorMessage.value = msg
                _isLoading.value = false
                Result.failure(e)
            }
        }
    }

    suspend fun removeProfilePhoto(): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val response = ApiClient.apiService.removeProfilePhoto(RemovePhotoRequest())
                if (response.isSuccessful && response.body()?.status == "success") {
                    val updated = _currentUser.value.copy(profileImage = "")
                    _currentUser.value = updated
                    _profileImageState.value = ""
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Profile photo removed."
                    Result.success(true)
                } else {
                    val rawError = try { response.errorBody()?.string() } catch (e: Exception) { null }
                    val serverMsg = try {
                        if (!rawError.isNullOrBlank()) {
                            val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                            parsed?.message
                        } else null
                    } catch (e: Exception) { null }
                    val msg = serverMsg ?: response.body()?.message ?: "Failed to remove photo."
                    _errorMessage.value = msg
                    _isLoading.value = false
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                val msg = "Photo removal failed: ${e.localizedMessage ?: "Network error"}"
                Log.e(TAG, msg, e)
                _errorMessage.value = msg
                _isLoading.value = false
                Result.failure(e)
            }
        }
    }

    suspend fun updateLocation(
        latitude: Double?,
        longitude: Double?,
        city: String,
        area: String,
        address: String
    ): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val req = UpdateLocationRequest(
                    latitude = latitude,
                    longitude = longitude,
                    city = city,
                    area = area,
                    address = address
                )
                val response = ApiClient.apiService.updateLocation(req)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val u = response.body()?.data?.user
                    val updated = _currentUser.value.copy(
                        latitude = u?.latitude ?: latitude,
                        longitude = u?.longitude ?: longitude,
                        city = u?.city ?: city,
                        area = u?.area ?: area,
                        address = u?.address ?: address
                    )
                    _currentUser.value = updated
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Location updated successfully!"
                    Result.success(updated)
                } else {
                    val msg = response.body()?.message ?: "Failed to update location."
                    _errorMessage.value = msg
                    _isLoading.value = false
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                val msg = "Location update failed: ${e.localizedMessage ?: "Network error"}"
                Log.e(TAG, msg, e)
                _errorMessage.value = msg
                _isLoading.value = false
                Result.failure(e)
            }
        }
    }

    suspend fun updateProfile(
        name: String,
        phone: String,
        city: String,
        area: String,
        address: String
    ): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val req = UpdateProfileRequest(
                    name = name.trim(),
                    phone = phone.trim(),
                    city = city.trim(),
                    area = area.trim(),
                    address = address.trim()
                )
                val response = ApiClient.apiService.updateProfile(req)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val u = response.body()?.data?.user
                    val updated = _currentUser.value.copy(
                        name = u?.name ?: name,
                        phone = u?.phone ?: phone,
                        city = u?.city ?: city,
                        area = u?.area ?: area,
                        address = u?.address ?: address
                    )
                    _currentUser.value = updated
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Profile updated successfully!"
                    Result.success(updated)
                } else {
                    val msg = response.body()?.message ?: "Failed to update profile."
                    _errorMessage.value = msg
                    _isLoading.value = false
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                val msg = "Profile update failed: ${e.localizedMessage ?: "Network error"}"
                Log.e(TAG, msg, e)
                _errorMessage.value = msg
                _isLoading.value = false
                Result.failure(e)
            }
        }
    }

    suspend fun changePassword(current: String, new: String, confirm: String): Result<String> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val response = ApiClient.apiService.changePassword(
                    ChangePasswordRequest(
                        currentPassword = current,
                        newPassword = new,
                        confirmPassword = confirm
                    )
                )

                if (response.isSuccessful && response.body()?.status == "success") {
                    val msg = response.body()?.message ?: "Password changed successfully."
                    _successMessage.value = msg
                    _isLoading.value = false
                    Result.success(msg)
                } else {
                    val errorMsg = response.body()?.message ?: run {
                        try {
                            val errJson = response.errorBody()?.string()
                            val parsed = Gson().fromJson(errJson, ApiResponse::class.java)
                            parsed?.message ?: "Failed to change password."
                        } catch (e: Exception) {
                            "Failed to change password (HTTP ${response.code()})."
                        }
                    }
                    _errorMessage.value = errorMsg
                    _isLoading.value = false
                    Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                val errorMsg = e.localizedMessage ?: "Network connection failed. Please check server."
                _errorMessage.value = errorMsg
                _isLoading.value = false
                Result.failure(Exception(errorMsg))
            }
        }
    }

    fun logout() {
        val tokenToRevoke = TokenManager.getToken()?.trim()
        TokenManager.clearSession()
        _currentUser.value = User()
        _profileImageState.value = ""
        PropertyRepository.clear()
        TenantRepository.clear()
        PaymentRepository.clear()
        MaintenanceRepository.clear()
        ChatRepository.clear()

        if (!tokenToRevoke.isNullOrBlank()) {
            scope.launch {
                try {
                    ApiClient.apiService.logoutWithToken("Bearer $tokenToRevoke")
                } catch (e: Exception) {
                    Log.w(TAG, "Logout remote call failed", e)
                }
            }
        }
    }

    private fun loadAllLiveUserData() {
        PropertyRepository.fetchProperties()
        TenantRepository.fetchTenants()
        PaymentRepository.fetchPayments()
        MaintenanceRepository.fetchRequests()
        ChatRepository.fetchConversations()
        ChatRepository.fetchMessages()
    }
}

object PropertyRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    val DEMO_CHENNAI_PROPERTIES = listOf(
        // Poonamallee
        Property(
            id = "demo_1",
            name = "Poonamallee Green Residency [DEMO LISTING]",
            address = "Trunk Road, Poonamallee",
            city = "Chennai",
            unitNumber = "Flat 201",
            propertyType = "Apartment",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 950.0,
            rentAmount = "₹18,000 / month",
            depositAmount = 54000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Well-ventilated 2 BHK apartment near Poonamallee Bus Terminus. Modular kitchen, private balcony, inverter wiring, and 24/7 security.",
            amenities = "Lift, Power Backup, 24x7 Security, Water Supply, Covered Parking",
            imageUrl = "uploads/properties/demo_chennai_1.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_2",
            name = "Trunk Road Garden House [DEMO LISTING]",
            address = "Trunk Road, Poonamallee",
            city = "Chennai",
            unitNumber = "House 12",
            propertyType = "House",
            bedrooms = 1,
            bathrooms = 1,
            areaSqFt = 600.0,
            rentAmount = "₹9,000 / month",
            depositAmount = 27000.0,
            furnishing = "Unfurnished",
            parking = "Open",
            description = "[DEMO LISTING - For project demonstration only] Affordable 1 BHK independent house in peaceful residential zone of Poonamallee with 24hr sweet water.",
            amenities = "Independent Water, Private Entrance, Two Wheeler Parking",
            imageUrl = "uploads/properties/demo_chennai_2.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_3",
            name = "Poonamallee Grand Heights [DEMO LISTING]",
            address = "Bypass Road, Poonamallee",
            city = "Chennai",
            unitNumber = "Flat 504",
            propertyType = "Apartment",
            bedrooms = 3,
            bathrooms = 3,
            areaSqFt = 1400.0,
            rentAmount = "₹30,000 / month",
            depositAmount = 90000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Premium 3 BHK apartment in gated society with swimming pool, gym, children play area, and clubhouse.",
            amenities = "Lift, Gym, Swimming Pool, Clubhouse, Power Backup, 24x7 Security",
            imageUrl = "uploads/properties/demo_chennai_3.jpg",
            status = "Vacant",
            isDemo = true
        ),

        // T. Nagar
        Property(
            id = "demo_4",
            name = "Usman Road Emerald Suites [DEMO LISTING]",
            address = "Usman Road, T. Nagar",
            city = "Chennai",
            unitNumber = "Flat 302",
            propertyType = "Apartment",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 900.0,
            rentAmount = "₹30,000 / month",
            depositAmount = 90000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Elegant 2 BHK apartment in prime T. Nagar. 5 mins walk to Mambalam railway station, shopping and metro.",
            amenities = "Lift, Power Backup, 24x7 Security, CCTV, Covered Parking",
            imageUrl = "uploads/properties/demo_chennai_4.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_5",
            name = "Ranganathan Luxury Studio [DEMO LISTING]",
            address = "Ranganathan Street, T. Nagar",
            city = "Chennai",
            unitNumber = "Studio 104",
            propertyType = "Apartment",
            bedrooms = 1,
            bathrooms = 1,
            areaSqFt = 600.0,
            rentAmount = "₹19,000 / month",
            depositAmount = 57000.0,
            furnishing = "Furnished",
            parking = "Open",
            description = "[DEMO LISTING - For project demonstration only] Fully furnished 1 BHK apartment with AC, smart TV, queen bed, refrigerator, microwave and Wi-Fi.",
            amenities = "Fully Furnished, AC, Smart TV, Wi-Fi Ready, Lift, Security",
            imageUrl = "uploads/properties/demo_chennai_5.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_6",
            name = "Panagal Royal Residency [DEMO LISTING]",
            address = "Panagal Park, T. Nagar",
            city = "Chennai",
            unitNumber = "Flat 601",
            propertyType = "Apartment",
            bedrooms = 3,
            bathrooms = 3,
            areaSqFt = 1300.0,
            rentAmount = "₹55,000 / month",
            depositAmount = 165000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Ultra-luxury 3 BHK apartment overlooking Panagal Park with marble flooring, modular kitchen and twin car parking.",
            amenities = "Twin Covered Parking, Gym, Lift, 100% Power Backup, Security",
            imageUrl = "uploads/properties/demo_chennai_6.jpg",
            status = "Vacant",
            isDemo = true
        ),

        // Anna Nagar
        Property(
            id = "demo_7",
            name = "Shanthi Colony View Apartment [DEMO LISTING]",
            address = "Shanthi Colony, Anna Nagar",
            city = "Chennai",
            unitNumber = "Flat 204",
            propertyType = "Apartment",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 1200.0,
            rentAmount = "₹25,000 / month",
            depositAmount = 75000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Serene 2 BHK apartment in prime Shanthi Colony near gourmet dining, shopping, hospitals and schools.",
            amenities = "Lift, Covered Parking, Security, Power Backup, Garden",
            imageUrl = "uploads/properties/demo_chennai_7.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_8",
            name = "Anna Nagar West Compact Flat [DEMO LISTING]",
            address = "2nd Avenue, Anna Nagar",
            city = "Chennai",
            unitNumber = "Flat 102",
            propertyType = "Apartment",
            bedrooms = 1,
            bathrooms = 1,
            areaSqFt = 614.0,
            rentAmount = "₹14,000 / month",
            depositAmount = 42000.0,
            furnishing = "Unfurnished",
            parking = "Open",
            description = "[DEMO LISTING - For project demonstration only] Well-maintained 1 BHK flat on 2nd Avenue with separate utility balcony, easy metro access and peaceful surroundings.",
            amenities = "24hr Water, Two Wheeler Parking, Security, Balcony",
            imageUrl = "uploads/properties/demo_chennai_8.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_9",
            name = "Anna Nagar Tower Premium Residence [DEMO LISTING]",
            address = "12th Main Road, Anna Nagar",
            city = "Chennai",
            unitNumber = "Flat 402",
            propertyType = "Apartment",
            bedrooms = 3,
            bathrooms = 3,
            areaSqFt = 1400.0,
            rentAmount = "₹50,000 / month",
            depositAmount = 150000.0,
            furnishing = "Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Premium fully furnished 3 BHK home near Anna Nagar Tower Park. Features Italian modular kitchen, leather sofas, ACs and high ceilings.",
            amenities = "Fully Furnished, Central AC, Gym, Swimming Pool, Lift, 2 Car Parking",
            imageUrl = "uploads/properties/demo_chennai_9.jpg",
            status = "Vacant",
            isDemo = true
        ),

        // West Tambaram
        Property(
            id = "demo_10",
            name = "Gandhi Road Cozy House [DEMO LISTING]",
            address = "Gandhi Road, West Tambaram",
            city = "Chennai",
            unitNumber = "Ground Floor",
            propertyType = "House",
            bedrooms = 1,
            bathrooms = 1,
            areaSqFt = 800.0,
            rentAmount = "₹12,000 / month",
            depositAmount = 36000.0,
            furnishing = "Unfurnished",
            parking = "Open",
            description = "[DEMO LISTING - For project demonstration only] Independent 1 BHK ground floor house with garden space, independent borewell, and peaceful atmosphere.",
            amenities = "Private Garden, Independent Borewell, Two Wheeler Parking",
            imageUrl = "uploads/properties/demo_chennai_10.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_11",
            name = "Mudichur Greens House [DEMO LISTING]",
            address = "Mudichur Road, West Tambaram",
            city = "Chennai",
            unitNumber = "House 7B",
            propertyType = "House",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 900.0,
            rentAmount = "₹16,000 / month",
            depositAmount = 48000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Modern 2 BHK house near Mudichur Road and Outer Ring Road with covered porch, modular kitchen and terrace access.",
            amenities = "Covered Parking, Private Terrace Access, Inverter Backup",
            imageUrl = "uploads/properties/demo_chennai_11.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_12",
            name = "West Tambaram Lakeside Villa [DEMO LISTING]",
            address = "Lake View Street, West Tambaram",
            city = "Chennai",
            unitNumber = "Villa 3",
            propertyType = "House",
            bedrooms = 3,
            bathrooms = 3,
            areaSqFt = 1700.0,
            rentAmount = "₹18,000 / month",
            depositAmount = 54000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Expansive 3 BHK independent house near lakeside with 3 attached baths, terrace and covered car parking.",
            amenities = "Private Terrace, Covered Car Parking, 24x7 Security, Garden",
            imageUrl = "uploads/properties/demo_chennai_12.jpg",
            status = "Vacant",
            isDemo = true
        ),

        // Tambaram
        Property(
            id = "demo_13",
            name = "GST Road Independent Haven [DEMO LISTING]",
            address = "GST Road, Tambaram",
            city = "Chennai",
            unitNumber = "House 44",
            propertyType = "House",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 800.0,
            rentAmount = "₹15,000 / month",
            depositAmount = 45000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Independent 2 BHK house with easy access to GST Road and Tambaram Railway Junction with covered parking.",
            amenities = "Covered Parking, Rainwater Harvesting, Inverter Wiring, 24hr Water",
            imageUrl = "uploads/properties/demo_chennai_13.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_14",
            name = "Tambaram Sanatorium Sky Suites [DEMO LISTING]",
            address = "Sanatorium Road, Tambaram",
            city = "Chennai",
            unitNumber = "Flat 305",
            propertyType = "Apartment",
            bedrooms = 2,
            bathrooms = 2,
            areaSqFt = 900.0,
            rentAmount = "₹15,000 / month",
            depositAmount = 45000.0,
            furnishing = "Semi-Furnished",
            parking = "Covered",
            description = "[DEMO LISTING - For project demonstration only] Modern 2 BHK apartment close to MEPZ SEZ, railway station and hospitals. Excellent ventilation.",
            amenities = "Lift, Power Backup, Gym, 24x7 Security, Covered Parking",
            imageUrl = "uploads/properties/demo_chennai_14.jpg",
            status = "Vacant",
            isDemo = true
        ),
        Property(
            id = "demo_15",
            name = "East Tambaram Budget Cottage [DEMO LISTING]",
            address = "Velachery Main Road, Tambaram",
            city = "Chennai",
            unitNumber = "Ground Floor",
            propertyType = "House",
            bedrooms = 1,
            bathrooms = 1,
            areaSqFt = 500.0,
            rentAmount = "₹8,000 / month",
            depositAmount = 24000.0,
            furnishing = "Unfurnished",
            parking = "Open",
            description = "[DEMO LISTING - For project demonstration only] Budget-friendly 1 BHK home close to Madras Christian College (MCC) and bus stop.",
            amenities = "24hr Water, Two Wheeler Parking, Separate EB Meter",
            imageUrl = "uploads/properties/demo_chennai_15.jpg",
            status = "Vacant",
            isDemo = true
        )
    )

    private val _propertiesFlow = MutableStateFlow<List<Property>>(DEMO_CHENNAI_PROPERTIES)
    val propertiesFlow: StateFlow<List<Property>> = _propertiesFlow.asStateFlow()
    val properties: List<Property> get() = _propertiesFlow.value

    private val _isLoadingFlow = MutableStateFlow(false)
    val isLoadingFlow: StateFlow<Boolean> = _isLoadingFlow.asStateFlow()

    private val _isPaginatingFlow = MutableStateFlow(false)
    val isPaginatingFlow: StateFlow<Boolean> = _isPaginatingFlow.asStateFlow()

    private val _hasMoreFlow = MutableStateFlow(true)
    val hasMoreFlow: StateFlow<Boolean> = _hasMoreFlow.asStateFlow()

    private var currentPage = 1
    private var lastQueryKey = ""
    private var lastFetchTimestamp = 0L
    private var lastCity: String? = null
    private var lastLocation: String? = null
    private var lastSearch: String? = null
    private var lastPropertyType: String? = null
    private var lastMinRent: Double? = null
    private var lastMaxRent: Double? = null
    private var lastBhk: Int? = null
    private var lastSort: String? = null

    private val _landlordStatsFlow = MutableStateFlow(LandlordStatsDto())
    val landlordStatsFlow: StateFlow<LandlordStatsDto> = _landlordStatsFlow.asStateFlow()

    fun clear() {
        _propertiesFlow.value = DEMO_CHENNAI_PROPERTIES
        _landlordStatsFlow.value = LandlordStatsDto()
        currentPage = 1
        lastQueryKey = ""
        lastFetchTimestamp = 0L
    }

    fun toggleFavorite(propertyId: String): Boolean {
        var isFav = false
        _propertiesFlow.value = _propertiesFlow.value.map { p ->
            if (p.id == propertyId) {
                isFav = !p.isFavorite
                p.copy(isFavorite = isFav)
            } else p
        }
        return isFav
    }

    suspend fun deleteProperty(propertyId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val numId = propertyId.toIntOrNull()
                if (numId != null) {
                    val response = ApiClient.apiService.deleteProperty(numId)
                    if (response.isSuccessful && response.body()?.status == "success") {
                        _propertiesFlow.value = _propertiesFlow.value.filter { it.id != propertyId }
                        fetchProperties(force = true)
                        return@withContext Result.success(true)
                    }
                }
                // Fallback local deletion
                _propertiesFlow.value = _propertiesFlow.value.filter { it.id != propertyId }
                Result.success(true)
            } catch (e: Exception) {
                _propertiesFlow.value = _propertiesFlow.value.filter { it.id != propertyId }
                Result.success(true)
            }
        }
    }

    fun fetchProperties(
        city: String? = null,
        location: String? = null,
        search: String? = null,
        propertyType: String? = null,
        minRent: Double? = null,
        maxRent: Double? = null,
        bhk: Int? = null,
        sort: String? = null,
        page: Int = 1,
        force: Boolean = false
    ) {
        val queryKey = "${city.orEmpty()}|${location.orEmpty()}|${search.orEmpty()}|${propertyType.orEmpty()}|${minRent ?: 0.0}|${maxRent ?: 0.0}|${bhk ?: 0}|${sort.orEmpty()}"
        val now = System.currentTimeMillis()

        // Debounce and avoid duplicate network calls when navigating back
        if (!force && page == 1 && queryKey == lastQueryKey && (now - lastFetchTimestamp) < 30_000L && _propertiesFlow.value.isNotEmpty()) {
            return
        }

        if (page > 1 && (_isPaginatingFlow.value || !_hasMoreFlow.value)) {
            return
        }

        if (page == 1) {
            _isLoadingFlow.value = true
            currentPage = 1
            lastQueryKey = queryKey
            lastCity = city
            lastLocation = location
            lastSearch = search
            lastPropertyType = propertyType
            lastMinRent = minRent
            lastMaxRent = maxRent
            lastBhk = bhk
            lastSort = sort
        } else {
            _isPaginatingFlow.value = true
        }

        scope.launch {
            try {
                val response = ApiClient.apiService.getProperties(
                    city = city?.takeIf { it.isNotBlank() && it != "All" },
                    location = location?.takeIf { it.isNotBlank() && it != "All" },
                    search = search?.takeIf { it.isNotBlank() },
                    propertyType = propertyType?.takeIf { it.isNotBlank() && it != "All" },
                    bhk = bhk,
                    minRent = minRent,
                    maxRent = maxRent,
                    sort = sort,
                    page = page,
                    limit = 10
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    val respData = response.body()?.data
                    val list = respData?.properties ?: emptyList()
                    val mappedList = list.map { dto ->
                        Property(
                            id = dto.id,
                            name = dto.name,
                            address = dto.address,
                            status = dto.status,
                            rentAmount = dto.rentAmount,
                            city = dto.city ?: "Chennai",
                            unitNumber = dto.unitNumber ?: "",
                            depositAmount = dto.depositAmount ?: 45000.0,
                            description = dto.description ?: "",
                            imageUrl = dto.imageUrl ?: "",
                            landlordName = dto.landlordName ?: "Rajesh Mehta",
                            landlordPhone = dto.landlordPhone ?: "+91 98230 11223",
                            bedrooms = dto.bedrooms ?: 2,
                            bathrooms = dto.bathrooms ?: 2,
                            areaSqFt = dto.areaSqFt ?: 1000.0,
                            propertyType = dto.propertyType ?: "Apartment",
                            furnishing = dto.furnishing ?: "Semi-Furnished",
                            parking = dto.parking ?: "Covered",
                            amenities = dto.amenities ?: "Lift, Power Backup, 24x7 Security",
                            isDemo = dto.isDemo ?: dto.name.contains("DEMO", ignoreCase = true)
                        )
                    }

                    if (page == 1) {
                        _propertiesFlow.value = mappedList
                    } else {
                        val currentList = _propertiesFlow.value
                        val existingIds = currentList.map { it.id }.toSet()
                        val newDistinct = mappedList.filter { it.id !in existingIds }
                        _propertiesFlow.value = currentList + newDistinct
                    }

                    currentPage = page
                    val pagination = respData?.pagination
                    _hasMoreFlow.value = pagination?.hasMore ?: (mappedList.size >= 10)
                    lastFetchTimestamp = System.currentTimeMillis()
                } else if (page == 1 && _propertiesFlow.value.isEmpty()) {
                    _propertiesFlow.value = filterLocalDemoProperties(location, search, propertyType, bhk)
                    _hasMoreFlow.value = false
                }
            } catch (e: Exception) {
                Log.w(TAG, "Property fetch failed", e)
                if (page == 1 && _propertiesFlow.value.isEmpty()) {
                    _propertiesFlow.value = filterLocalDemoProperties(location, search, propertyType, bhk)
                    _hasMoreFlow.value = false
                }
            } finally {
                _isLoadingFlow.value = false
                _isPaginatingFlow.value = false
            }
            fetchStats()
        }
    }

    fun loadNextPage() {
        if (!_isPaginatingFlow.value && _hasMoreFlow.value) {
            fetchProperties(
                city = lastCity,
                location = lastLocation,
                search = lastSearch,
                propertyType = lastPropertyType,
                minRent = lastMinRent,
                maxRent = lastMaxRent,
                bhk = lastBhk,
                sort = lastSort,
                page = currentPage + 1,
                force = true
            )
        }
    }

    private fun filterLocalDemoProperties(
        location: String?,
        search: String?,
        propertyType: String?,
        bhk: Int?
    ): List<Property> {
        return DEMO_CHENNAI_PROPERTIES.filter { p ->
            val matchLoc = location.isNullOrBlank() || location == "All" ||
                p.address.contains(location, ignoreCase = true) ||
                p.name.contains(location, ignoreCase = true)
            val matchSearch = search.isNullOrBlank() ||
                p.name.contains(search, ignoreCase = true) ||
                p.address.contains(search, ignoreCase = true)
            val matchType = propertyType.isNullOrBlank() || propertyType == "All" ||
                p.propertyType.equals(propertyType, ignoreCase = true)
            val matchBhk = bhk == null || bhk == 0 || p.bedrooms == bhk
            matchLoc && matchSearch && matchType && matchBhk
        }
    }

    fun fetchStats() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getLandlordStats()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val stats = response.body()?.data
                    if (stats != null) {
                        _landlordStatsFlow.value = stats
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Stats fetch failed", e)
            }
        }
    }

    suspend fun createProperty(
        title: String,
        address: String,
        city: String,
        rentAmount: Double,
        photoPart: MultipartBody.Part? = null
    ): Result<Property> {
        return withContext(Dispatchers.IO) {
            try {
                val response = if (photoPart != null) {
                    val textType = "text/plain".toMediaTypeOrNull()
                    val parts = mapOf(
                        "title" to title.trim().toRequestBody(textType),
                        "address" to address.trim().toRequestBody(textType),
                        "city" to city.trim().toRequestBody(textType),
                        "rent_amount" to rentAmount.toString().toRequestBody(textType),
                        "status" to "Vacant".toRequestBody(textType)
                    )
                    ApiClient.apiService.createPropertyMultipart(parts, photoPart)
                } else {
                    val req = CreatePropertyRequest(
                        title = title.trim(),
                        address = address.trim(),
                        city = city.trim(),
                        rentAmount = rentAmount
                    )
                    ApiClient.apiService.createProperty(req)
                }

                if (response.isSuccessful && response.body()?.status == "success") {
                    val dto = response.body()?.data
                    fetchProperties()
                    if (dto != null) {
                        Result.success(
                            Property(
                                id = dto.id,
                                name = dto.name,
                                address = dto.address,
                                status = dto.status,
                                rentAmount = dto.rentAmount,
                                city = dto.city ?: city,
                                unitNumber = dto.unitNumber ?: "",
                                depositAmount = dto.depositAmount ?: 0.0,
                                description = dto.description ?: "",
                                imageUrl = dto.imageUrl ?: ""
                            )
                        )
                    } else {
                        Result.success(Property(id = "1", name = title, address = address, status = "Vacant", rentAmount = "₹$rentAmount"))
                    }
                } else {
                    Result.failure(Exception(response.body()?.message ?: "Failed to create property"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateProperty(
        id: Int,
        title: String,
        address: String,
        city: String,
        rentAmount: Double,
        depositAmount: Double,
        bhk: Int,
        bathrooms: Int,
        areaSqFt: Double,
        furnishing: String,
        parking: String,
        description: String,
        status: String,
        landlordName: String,
        landlordPhone: String,
        photoPart: MultipartBody.Part? = null
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = if (photoPart != null) {
                val textType = "text/plain".toMediaTypeOrNull()
                val parts = mapOf(
                    "id" to id.toString().toRequestBody(textType),
                    "title" to title.trim().toRequestBody(textType),
                    "address" to address.trim().toRequestBody(textType),
                    "city" to city.trim().toRequestBody(textType),
                    "rent_amount" to rentAmount.toString().toRequestBody(textType),
                    "deposit_amount" to depositAmount.toString().toRequestBody(textType),
                    "bhk" to bhk.toString().toRequestBody(textType),
                    "bathrooms" to bathrooms.toString().toRequestBody(textType),
                    "area_sqft" to areaSqFt.toString().toRequestBody(textType),
                    "furnishing" to furnishing.trim().toRequestBody(textType),
                    "parking" to parking.trim().toRequestBody(textType),
                    "description" to description.trim().toRequestBody(textType),
                    "status" to status.trim().toRequestBody(textType),
                    "landlord_name" to landlordName.trim().toRequestBody(textType),
                    "landlord_phone" to landlordPhone.trim().toRequestBody(textType)
                )
                ApiClient.apiService.updatePropertyMultipart(parts, photoPart)
            } else {
                ApiClient.apiService.updateProperty(
                    UpdatePropertyRequest(
                        id = id,
                        title = title.trim(),
                        address = address.trim(),
                        city = city.trim(),
                        rentAmount = rentAmount,
                        depositAmount = depositAmount,
                        bhk = bhk,
                        bathrooms = bathrooms,
                        areaSqFt = areaSqFt,
                        furnishing = furnishing.trim(),
                        parking = parking.trim(),
                        description = description.trim(),
                        status = status.trim(),
                        landlordName = landlordName.trim(),
                        landlordPhone = landlordPhone.trim()
                    )
                )
            }
            if (response.isSuccessful && response.body()?.status == "success") {
                fetchProperties(force = true)
                Result.success(true)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Failed to update property"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

object TenantRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _tenantsFlow = MutableStateFlow<List<Tenant>>(emptyList())
    val tenantsFlow: StateFlow<List<Tenant>> = _tenantsFlow.asStateFlow()
    val tenants: List<Tenant> get() = _tenantsFlow.value

    private val _summaryFlow = MutableStateFlow(TenantSummary())
    val summaryFlow: StateFlow<TenantSummary> = _summaryFlow.asStateFlow()

    private val _isLoadingFlow = MutableStateFlow(false)
    val isLoadingFlow: StateFlow<Boolean> = _isLoadingFlow.asStateFlow()

    private val _errorFlow = MutableStateFlow<String?>(null)
    val errorFlow: StateFlow<String?> = _errorFlow.asStateFlow()

    private var lastQueryKey: String? = null
    private var lastFetchTime: Long = 0L

    fun clear() {
        _tenantsFlow.value = emptyList()
        _summaryFlow.value = TenantSummary()
        _errorFlow.value = null
        lastQueryKey = null
        lastFetchTime = 0L
    }

    fun fetchTenants(search: String? = null, status: String? = null, force: Boolean = false) {
        val queryKey = "${search.orEmpty()}|${status.orEmpty()}"
        val now = System.currentTimeMillis()
        if (!force && queryKey == lastQueryKey && (now - lastFetchTime) < 15_000L && _tenantsFlow.value.isNotEmpty()) {
            return
        }
        lastQueryKey = queryKey
        _isLoadingFlow.value = true
        _errorFlow.value = null

        scope.launch {
            try {
                val response = ApiClient.apiService.getTenants(
                    search = search?.takeIf { it.isNotBlank() },
                    status = status?.takeIf { it.isNotBlank() && it != "All" }
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    data?.summary?.let { s ->
                        _summaryFlow.value = TenantSummary(
                            totalActive = s.totalActive,
                            paidCount = s.paidCount,
                            pendingCount = s.pendingCount,
                            overdueCount = s.overdueCount
                        )
                    }
                    val list = data?.tenants ?: emptyList()
                    _tenantsFlow.value = list.map { dto ->
                        Tenant(
                            id = dto.id,
                            initials = dto.initials,
                            name = dto.name,
                            propertyDetails = dto.propertyDetails,
                            phone = dto.phone,
                            status = dto.status,
                            leaseEnds = dto.leaseEnds,
                            leaseId = dto.leaseId ?: "",
                            email = dto.email ?: "",
                            profileImage = dto.profileImage ?: "",
                            propertyId = dto.propertyId ?: "",
                            propertyName = dto.propertyName ?: "",
                            unitNumber = dto.unitNumber ?: "",
                            monthlyRent = dto.monthlyRent ?: 0.0,
                            depositAmount = dto.depositAmount ?: 0.0,
                            joiningDate = dto.joiningDate ?: "",
                            agreementStatus = dto.agreementStatus ?: "Active"
                        )
                    }
                    lastFetchTime = System.currentTimeMillis()
                } else {
                    _errorFlow.value = response.body()?.message ?: "Failed to load tenants"
                }
            } catch (e: Exception) {
                Log.w(TAG, "Tenant fetch failed", e)
                _errorFlow.value = "Network error: ${e.localizedMessage ?: "Unable to fetch tenants"}"
            } finally {
                _isLoadingFlow.value = false
            }
        }
    }

    suspend fun addTenant(
        name: String,
        phone: String,
        email: String,
        propertyId: Int,
        monthlyRent: Double,
        securityDeposit: Double,
        moveInDate: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val req = AddTenantRequest(
                name = name.trim(),
                phone = phone.trim(),
                email = email.trim(),
                propertyId = propertyId,
                monthlyRent = monthlyRent,
                securityDeposit = securityDeposit,
                moveInDate = moveInDate.trim()
            )
            val response = ApiClient.apiService.addTenant(req)
            if (response.isSuccessful && response.body()?.status == "success") {
                fetchTenants(force = true)
                PropertyRepository.fetchProperties(force = true)
                Result.success(true)
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to add tenant")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTenant(
        leaseId: Int,
        tenantId: Int,
        name: String,
        phone: String,
        email: String,
        monthlyRent: Double,
        securityDeposit: Double
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val req = UpdateTenantRequest(
                leaseId = leaseId,
                tenantId = tenantId,
                name = name.trim(),
                phone = phone.trim(),
                email = email.trim(),
                monthlyRent = monthlyRent,
                securityDeposit = securityDeposit
            )
            val response = ApiClient.apiService.updateTenant(req)
            if (response.isSuccessful && response.body()?.status == "success") {
                fetchTenants(force = true)
                Result.success(true)
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to update tenant")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTenant(leaseId: Int, tenantId: Int): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.deleteTenant(DeleteTenantRequest(leaseId, tenantId))
            if (response.isSuccessful && response.body()?.status == "success") {
                fetchTenants(force = true)
                PropertyRepository.fetchProperties(force = true)
                Result.success(true)
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to remove tenant")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTenantDetails(tenantId: String?, leaseId: String?): Result<TenantDetail> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.getTenantDetails(tenantId = tenantId, leaseId = leaseId)
            if (response.isSuccessful && response.body()?.status == "success") {
                val d = response.body()?.data ?: return@withContext Result.failure(Exception("Empty details"))
                Result.success(
                    TenantDetail(
                        id = d.id,
                        leaseId = d.leaseId,
                        name = d.name,
                        email = d.email,
                        phone = d.phone,
                        profileImage = d.profileImage ?: "",
                        propertyId = d.propertyId,
                        propertyName = d.propertyName,
                        propertyAddress = d.propertyAddress,
                        propertyCity = d.propertyCity,
                        unitNumber = d.unitNumber ?: "",
                        landlordName = d.landlordName ?: "",
                        landlordPhone = d.landlordPhone ?: "",
                        monthlyRent = d.monthlyRent,
                        depositAmount = d.depositAmount,
                        joiningDate = d.joiningDate,
                        leaseEnds = d.leaseEnds,
                        agreementStatus = d.agreementStatus,
                        payments = d.payments.map { p ->
                            TenantPaymentRecord(p.id, p.amount, p.dueDate, p.paidDate ?: "", p.status, p.method ?: "")
                        },
                        maintenanceRequests = d.maintenanceRequests.map { m ->
                            TenantMaintenanceRecord(m.id, m.title, m.description ?: "", m.status, m.priority ?: "Medium", m.createdAt)
                        }
                    )
                )
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to load details")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateInvitation(propertyId: Int, monthlyRent: Double? = null, depositAmount: Double? = null): Result<InvitationInfo> =
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.generateInvitation(
                    GenerateInvitationRequest(propertyId, monthlyRent, depositAmount)
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    val d = response.body()?.data ?: return@withContext Result.failure(Exception("No code returned"))
                    Result.success(
                        InvitationInfo(
                            invitationCode = d.invitationCode,
                            propertyId = d.propertyId,
                            propertyTitle = d.propertyTitle,
                            monthlyRent = d.monthlyRent ?: 0.0,
                            depositAmount = d.depositAmount ?: 0.0,
                            expiresAt = d.expiresAt ?: ""
                        )
                    )
                } else {
                    val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to generate code")
                    Result.failure(Exception(err))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun verifyInvitation(code: String): Result<InvitationInfo> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.verifyInvitation(code.trim())
            if (response.isSuccessful && response.body()?.status == "success") {
                val d = response.body()?.data ?: return@withContext Result.failure(Exception("Invalid code"))
                Result.success(
                    InvitationInfo(
                        invitationCode = d.invitationCode,
                        propertyId = d.propertyId,
                        propertyTitle = d.propertyTitle,
                        propertyAddress = d.propertyAddress ?: "",
                        landlordName = d.landlordName ?: "",
                        monthlyRent = d.monthlyRent ?: 0.0,
                        depositAmount = d.depositAmount ?: 0.0
                    )
                )
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Invalid invitation code")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun assignTenantWithCode(code: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.assignTenant(AssignTenantRequest(invitationCode = code.trim()))
            if (response.isSuccessful && response.body()?.status == "success") {
                PropertyRepository.fetchProperties(force = true)
                Result.success(true)
            } else {
                val err = parseApiError(response.errorBody()?.string(), response.body()?.message ?: "Failed to join property")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseApiError(rawError: String?, fallback: String): String {
        return try {
            if (!rawError.isNullOrBlank()) {
                val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                parsed?.message ?: fallback
            } else fallback
        } catch (e: Exception) {
            fallback
        }
    }
}

object PaymentRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val paymentsList = MutableStateFlow<List<RentalPayment>>(emptyList())
    val payments: StateFlow<List<RentalPayment>> = paymentsList.asStateFlow()

    private val _currentReceipt = MutableStateFlow<RentReceipt?>(null)
    val currentReceipt: StateFlow<RentReceipt?> = _currentReceipt.asStateFlow()

    fun clear() {
        paymentsList.value = emptyList()
        _currentReceipt.value = null
    }

    fun fetchPayments(status: String? = null) {
        scope.launch {
            try {
                val response = ApiClient.apiService.getPayments(status)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.payments
                    if (list != null) {
                        paymentsList.value = list.map { dto ->
                            RentalPayment(
                                id = dto.id,
                                tenantName = dto.tenantName,
                                propertyDetails = dto.propertyDetails,
                                amount = dto.amount,
                                status = dto.status,
                                dateOrDue = dto.dateOrDue,
                                paymentMethod = dto.paymentMethod ?: ""
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Payments fetch failed", e)
            }
        }
    }

    suspend fun verifyAndPay(paymentId: String, method: String): Result<RentReceipt> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.verifyPayment(
                    VerifyPaymentRequest(
                        paymentId = paymentId.toIntOrNull() ?: 1,
                        method = method,
                        isDevMock = true
                    )
                )

                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    val r = data?.receipt
                    val receipt = if (r != null) {
                        RentReceipt(
                            id = r.id,
                            receiptNumber = r.receiptNumber,
                            issueDate = r.issueDate,
                            tenantName = r.tenantName,
                            landlordName = r.landlordName,
                            propertyDetails = r.propertyDetails,
                            amount = r.amount,
                            paymentMethod = r.paymentMethod,
                            transactionId = r.transactionId,
                            notes = r.notes ?: ""
                        )
                    } else {
                        RentReceipt(
                            receiptNumber = "REC-PAID-${System.currentTimeMillis()}",
                            issueDate = "Today",
                            tenantName = AuthRepository.currentUser.value.name,
                            amount = "₹15,000",
                            paymentMethod = method
                        )
                    }

                    _currentReceipt.value = receipt
                    fetchPayments() // Refresh live payments
                    PropertyRepository.fetchStats()

                    Result.success(receipt)
                } else {
                    val msg = response.body()?.message ?: "Payment verification failed."
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Payment verification network error", e)
                Result.failure(e)
            }
        }
    }

    fun fetchReceipt(paymentId: String? = null) {
        scope.launch {
            try {
                val response = ApiClient.apiService.getReceipt(paymentId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val r = response.body()?.data?.receipt
                    if (r != null) {
                        _currentReceipt.value = RentReceipt(
                            id = r.id,
                            receiptNumber = r.receiptNumber,
                            issueDate = r.issueDate,
                            tenantName = r.tenantName,
                            landlordName = r.landlordName,
                            propertyDetails = r.propertyDetails,
                            amount = r.amount,
                            paymentMethod = r.paymentMethod,
                            transactionId = r.transactionId,
                            notes = r.notes ?: ""
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Receipt fetch failed", e)
            }
        }
    }

    fun markAsPaid(paymentId: String, method: String) {
        scope.launch {
            verifyAndPay(paymentId, method)
        }
    }
}

object MaintenanceRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val requestsList = MutableStateFlow<List<MaintenanceRequest>>(emptyList())
    val requests: StateFlow<List<MaintenanceRequest>> = requestsList.asStateFlow()

    private val _selectedRequest = MutableStateFlow<MaintenanceRequest?>(null)
    val selectedRequest: StateFlow<MaintenanceRequest?> = _selectedRequest.asStateFlow()

    fun clear() {
        requestsList.value = emptyList()
        _selectedRequest.value = null
    }

    fun selectRequest(request: MaintenanceRequest) {
        _selectedRequest.value = request
    }

    fun fetchRequests() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getMaintenanceRequests()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.requests
                    if (list != null) {
                        requestsList.value = list.map { dto ->
                            MaintenanceRequest(
                                id = dto.id,
                                title = dto.title,
                                category = dto.category,
                                date = dto.date,
                                priority = dto.priority,
                                status = dto.status,
                                description = dto.description,
                                note = dto.note ?: "",
                                imagePath = dto.imagePath ?: ""
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Maintenance fetch failed", e)
            }
        }
    }

    suspend fun submitRequest(
        title: String,
        category: String,
        description: String,
        priority: String,
        photoPart: MultipartBody.Part? = null
    ): Result<MaintenanceRequest> {
        return withContext(Dispatchers.IO) {
            try {
                val response = if (photoPart != null) {
                    val textType = "text/plain".toMediaTypeOrNull()
                    val parts = mapOf(
                        "title" to title.trim().toRequestBody(textType),
                        "category" to category.trim().toRequestBody(textType),
                        "description" to description.trim().toRequestBody(textType),
                        "priority" to priority.trim().toRequestBody(textType)
                    )
                    ApiClient.apiService.createMaintenanceRequestMultipart(parts, photoPart)
                } else {
                    ApiClient.apiService.createMaintenanceRequest(
                        CreateMaintenanceRequest(
                            title = title.trim(),
                            category = category.trim(),
                            description = description.trim(),
                            priority = priority.trim()
                        )
                    )
                }

                if (response.isSuccessful && response.body()?.status == "success") {
                    val created = response.body()?.data
                    if (created != null) {
                        val newReq = MaintenanceRequest(
                            id = created.id,
                            title = created.title,
                            category = created.category,
                            date = created.date,
                            priority = created.priority,
                            status = created.status,
                            description = created.description,
                            note = created.note ?: "",
                            imagePath = created.imagePath ?: ""
                        )
                        _selectedRequest.value = newReq
                        fetchRequests()
                        Result.success(newReq)
                    } else {
                        Result.failure(Exception("Empty response from server"))
                    }
                } else {
                    val msg = response.body()?.message ?: "Failed to submit maintenance request."
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Create maintenance network error", e)
                Result.failure(e)
            }
        }
    }

    suspend fun advanceStatus(code: String, nextStatus: String, note: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.updateMaintenanceStatus(
                    UpdateMaintenanceStatusRequest(
                        requestId = code,
                        status = nextStatus,
                        note = note
                    )
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    fetchRequests()
                    Result.success(true)
                } else {
                    Result.failure(Exception(response.body()?.message ?: "Status update failed"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun addRequest(title: String, category: String, description: String, priority: String) {
        scope.launch {
            submitRequest(title, category, description, priority)
        }
    }
}

object ChatRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val messagesList = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = messagesList.asStateFlow()

    private val conversationsListFlow = MutableStateFlow<List<Conversation>>(emptyList())
    val conversationsFlow: StateFlow<List<Conversation>> = conversationsListFlow.asStateFlow()
    val conversations: List<Conversation> get() = conversationsListFlow.value

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _activeChatTitle = MutableStateFlow<String?>(null)
    val activeChatTitle: StateFlow<String?> = _activeChatTitle.asStateFlow()

    private val _sendError = MutableStateFlow<String?>(null)
    val sendError: StateFlow<String?> = _sendError.asStateFlow()

    fun setActiveConversation(conversationId: String?, title: String? = null) {
        _activeConversationId.value = conversationId
        if (!title.isNullOrBlank()) _activeChatTitle.value = title
    }

    fun clearSendError() {
        _sendError.value = null
    }

    fun clear() {
        messagesList.value = emptyList()
        conversationsListFlow.value = emptyList()
        _activeConversationId.value = null
        _activeChatTitle.value = null
        _sendError.value = null
    }

    fun fetchConversations() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getConversations()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.conversations
                    if (list != null) {
                        conversationsListFlow.value = list.map { dto ->
                            Conversation(
                                id = dto.id,
                                name = dto.name,
                                initials = dto.initials,
                                category = dto.category,
                                lastMessage = dto.lastMessage,
                                time = dto.time,
                                unreadCount = dto.unreadCount
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Conversations fetch failed", e)
            }
        }
    }

    fun fetchMessages(conversationId: String? = null) {
        val targetId = conversationId ?: _activeConversationId.value
        if (!conversationId.isNullOrBlank()) {
            _activeConversationId.value = conversationId
        }
        scope.launch {
            try {
                val response = ApiClient.apiService.getMessages(targetId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    data?.conversationId?.let { _activeConversationId.value = it.toString() }
                    val list = data?.messages
                    if (list != null) {
                        messagesList.value = list.map { dto ->
                            ChatMessage(
                                id = dto.id,
                                senderName = dto.senderName,
                                text = dto.text,
                                time = dto.time,
                                isFromMe = dto.isFromMe,
                                isRead = dto.isRead
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Messages fetch failed", e)
            }
        }
    }

    fun sendMessage(
        text: String,
        conversationId: String? = null,
        propertyId: Int? = null,
        onResult: ((Boolean, String?) -> Unit)? = null
    ) {
        if (text.isBlank()) return
        val targetConvId = conversationId?.toIntOrNull() ?: _activeConversationId.value?.toIntOrNull() ?: 0
        _sendError.value = null
        scope.launch {
            try {
                val response = ApiClient.apiService.sendMessage(
                    SendMessageRequest(
                        conversationId = targetConvId,
                        text = text.trim(),
                        propertyId = propertyId
                    )
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    fetchMessages(if (targetConvId > 0) targetConvId.toString() else null)
                    fetchConversations()
                    withContext(Dispatchers.Main) {
                        onResult?.invoke(true, null)
                    }
                } else {
                    val errMsg = response.body()?.message ?: "Failed to send message (${response.code()})"
                    _sendError.value = errMsg
                    withContext(Dispatchers.Main) {
                        onResult?.invoke(false, errMsg)
                    }
                }
            } catch (e: Exception) {
                val errMsg = e.localizedMessage ?: "Network error sending message"
                Log.w(TAG, "Send message failed", e)
                _sendError.value = errMsg
                withContext(Dispatchers.Main) {
                    onResult?.invoke(false, errMsg)
                }
            }
        }
    }
}

object RentalPredictionRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _predictionResult = MutableStateFlow<RentalPredictionData?>(null)
    val predictionResult: StateFlow<RentalPredictionData?> = _predictionResult.asStateFlow()

    private val _predictionHistory = MutableStateFlow<List<PredictionHistoryItemDto>>(emptyList())
    val predictionHistory: StateFlow<List<PredictionHistoryItemDto>> = _predictionHistory.asStateFlow()

    private val _recommendations = MutableStateFlow<List<Property>>(emptyList())
    val recommendations: StateFlow<List<Property>> = _recommendations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearState() {
        _predictionResult.value = null
        _errorMessage.value = null
    }

    suspend fun predictRent(request: RentPredictionRequest): Result<RentalPredictionData> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Always use the latest saved bearer token from TokenManager
                val currentToken = TokenManager.getToken()?.trim()
                val finalRequest = if (!currentToken.isNullOrBlank()) {
                    request.copy(token = currentToken)
                } else {
                    request
                }

                val response = ApiClient.apiService.predictRent(finalRequest)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val result = response.body()?.data ?: throw Exception("Prediction response missing data")
                    _predictionResult.value = result
                    _isLoading.value = false
                    // Auto-refresh history
                    fetchPredictionHistory()
                    Result.success(result)
                } else {
                    val code = response.code()
                    val rawError = response.errorBody()?.string()
                    val serverMsg = try {
                        val parsed = Gson().fromJson(rawError, ApiResponse::class.java)
                        parsed?.message
                    } catch (e: Exception) {
                        null
                    }

                    val detailedMsg = when (code) {
                        400 -> serverMsg ?: "Validation error (400): Please check the property details."
                        401 -> {
                            TokenManager.clearSession()
                            val detail = serverMsg ?: "Authentication token missing or invalid"
                            "Session unauthorized (401): $detail. Please log in again to continue."
                        }
                        403 -> serverMsg ?: "Access forbidden (403): You do not have permission to perform predictions."
                        404 -> "AI Prediction API endpoint not found (404). Verify server configuration."
                        500, 502, 503 -> serverMsg ?: "The RentMate Machine Learning service is currently unavailable ($code). Please ensure Flask is running on port 5000."
                        else -> serverMsg ?: "Prediction failed (HTTP $code)."
                    }

                    Log.e(TAG, "predictRent failure: HTTP $code - $detailedMsg | Raw: $rawError")
                    _errorMessage.value = detailedMsg
                    _isLoading.value = false
                    Result.failure(Exception(detailedMsg))
                }
            } catch (e: Exception) {
                val errMsg = e.localizedMessage ?: "Failed to reach server. Please check your network connection."
                Log.e(TAG, "predictRent network exception", e)
                _errorMessage.value = errMsg
                _isLoading.value = false
                Result.failure(e)
            }
        }
    }

    fun fetchPredictionHistory() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getPredictionHistory()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.history ?: emptyList()
                    _predictionHistory.value = list
                }
            } catch (e: Exception) {
                Log.w(TAG, "Fetch prediction history failed", e)
            }
        }
    }

    fun fetchRecommendations(
        propertyId: String? = null,
        city: String? = null,
        propertyType: String? = null,
        maxRent: Double? = null,
        bedrooms: Int? = null
    ) {
        scope.launch {
            try {
                val response = ApiClient.apiService.getRecommendations(
                    propertyId = propertyId,
                    city = city,
                    propertyType = propertyType,
                    maxRent = maxRent,
                    bedrooms = bedrooms
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    val dtoList = response.body()?.data?.properties ?: emptyList()
                    _recommendations.value = dtoList.map { dto ->
                        Property(
                            id = dto.id,
                            name = dto.name,
                            address = dto.address,
                            status = dto.status,
                            rentAmount = dto.rentAmount
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Fetch recommendations failed", e)
            }
        }
    }
}

object LocationRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _states = MutableStateFlow(listOf("Tamil Nadu"))
    val states: StateFlow<List<String>> = _states.asStateFlow()

    private val _districts = MutableStateFlow<List<String>>(emptyList())
    val districts: StateFlow<List<String>> = _districts.asStateFlow()

    private val _cities = MutableStateFlow<List<String>>(emptyList())
    val cities: StateFlow<List<String>> = _cities.asStateFlow()

    private val _localities = MutableStateFlow<List<String>>(emptyList())
    val localities: StateFlow<List<String>> = _localities.asStateFlow()

    private val _suggestions = MutableStateFlow<List<LocationItemDto>>(emptyList())
    val suggestions: StateFlow<List<LocationItemDto>> = _suggestions.asStateFlow()

    fun loadDistricts(state: String = "Tamil Nadu") {
        scope.launch {
            try {
                val res = ApiClient.apiService.getLocations(action = "districts", state = state)
                if (res.isSuccessful && res.body()?.status == "success") {
                    _districts.value = res.body()?.data?.values ?: emptyList()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to load districts", e)
            }
        }
    }

    fun loadCities(district: String, state: String = "Tamil Nadu") {
        scope.launch {
            try {
                val res = ApiClient.apiService.getLocations(action = "cities", state = state, district = district)
                if (res.isSuccessful && res.body()?.status == "success") {
                    _cities.value = res.body()?.data?.values ?: emptyList()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to load cities", e)
            }
        }
    }

    fun loadLocalities(city: String, district: String = "", state: String = "Tamil Nadu") {
        scope.launch {
            try {
                val res = ApiClient.apiService.getLocations(action = "localities", state = state, district = district, city = city)
                if (res.isSuccessful && res.body()?.status == "success") {
                    _localities.value = res.body()?.data?.values ?: emptyList()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to load localities", e)
            }
        }
    }

    fun searchAutocomplete(query: String, state: String = "Tamil Nadu") {
        if (query.isBlank()) {
            _suggestions.value = emptyList()
            return
        }
        scope.launch {
            try {
                val res = ApiClient.apiService.getLocations(state = state, query = query.trim())
                if (res.isSuccessful && res.body()?.status == "success") {
                    _suggestions.value = res.body()?.data?.items ?: emptyList()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Location autocomplete failed", e)
            }
        }
    }
}