package com.smamove.rentmate.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.data.remote.dto.*
import com.smamove.rentmate.model.*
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

    fun initSession(context: Context) {
        TokenManager.init(context)
        val savedUser = TokenManager.getSavedUser()
        val token = TokenManager.getToken()
        if (savedUser != null && !token.isNullOrBlank()) {
            _currentUser.value = savedUser
            scope.launch {
                refreshProfile()
                loadAllLiveUserData()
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

    suspend fun loginAsync(email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            try {
                val cleanEmail = email.trim().lowercase()
                val response = ApiClient.apiService.login(
                    LoginRequest(
                        email = cleanEmail,
                        password = password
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
                            profileImage = u.profileImage ?: _currentUser.value.profileImage,
                            latitude = u.latitude ?: _currentUser.value.latitude,
                            longitude = u.longitude ?: _currentUser.value.longitude,
                            city = u.city ?: _currentUser.value.city,
                            area = u.area ?: _currentUser.value.area,
                            address = u.address ?: _currentUser.value.address
                        )
                        _currentUser.value = refreshed
                        TokenManager.saveUser(refreshed)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to refresh profile from database", e)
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
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Profile photo updated successfully!"
                    Result.success(path)
                } else {
                    val msg = response.body()?.message ?: "Failed to upload profile photo."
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
                    TokenManager.saveUser(updated)
                    _isLoading.value = false
                    _successMessage.value = "Profile photo removed."
                    Result.success(true)
                } else {
                    val msg = response.body()?.message ?: "Failed to remove photo."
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
        scope.launch {
            try {
                ApiClient.apiService.logout()
            } catch (e: Exception) {
                Log.w(TAG, "Logout remote call failed", e)
            }
            TokenManager.clearSession()
        }
        _currentUser.value = User()
        PropertyRepository.clear()
        TenantRepository.clear()
        PaymentRepository.clear()
        MaintenanceRepository.clear()
        ChatRepository.clear()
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

    private val _propertiesFlow = MutableStateFlow<List<Property>>(emptyList())
    val propertiesFlow: StateFlow<List<Property>> = _propertiesFlow.asStateFlow()
    val properties: List<Property> get() = _propertiesFlow.value

    private val _landlordStatsFlow = MutableStateFlow(LandlordStatsDto())
    val landlordStatsFlow: StateFlow<LandlordStatsDto> = _landlordStatsFlow.asStateFlow()

    fun clear() {
        _propertiesFlow.value = emptyList()
        _landlordStatsFlow.value = LandlordStatsDto()
    }

    fun fetchProperties(city: String? = null) {
        scope.launch {
            try {
                val response = ApiClient.apiService.getProperties(city = city)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.properties
                    if (list != null) {
                        _propertiesFlow.value = list.map { dto ->
                            Property(
                                id = dto.id,
                                name = dto.name,
                                address = dto.address,
                                status = dto.status,
                                rentAmount = dto.rentAmount
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Property fetch failed", e)
            }
            fetchStats()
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
}

object TenantRepository {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _tenantsFlow = MutableStateFlow<List<Tenant>>(emptyList())
    val tenantsFlow: StateFlow<List<Tenant>> = _tenantsFlow.asStateFlow()
    val tenants: List<Tenant> get() = _tenantsFlow.value

    fun clear() {
        _tenantsFlow.value = emptyList()
    }

    fun fetchTenants() {
        scope.launch {
            try {
                val response = ApiClient.apiService.getTenants()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.tenants
                    if (list != null) {
                        _tenantsFlow.value = list.map { dto ->
                            Tenant(
                                id = dto.id,
                                initials = dto.initials,
                                name = dto.name,
                                propertyDetails = dto.propertyDetails,
                                phone = dto.phone,
                                status = dto.status,
                                leaseEnds = dto.leaseEnds
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Tenant fetch failed", e)
            }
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
                                note = dto.note ?: ""
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Maintenance fetch failed", e)
            }
        }
    }

    suspend fun submitRequest(title: String, category: String, description: String, priority: String): Result<MaintenanceRequest> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.createMaintenanceRequest(
                    CreateMaintenanceRequest(
                        title = title.trim(),
                        category = category.trim(),
                        description = description.trim(),
                        priority = priority.trim()
                    )
                )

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
                            note = created.note ?: ""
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

    fun clear() {
        messagesList.value = emptyList()
        conversationsListFlow.value = emptyList()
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
        scope.launch {
            try {
                val response = ApiClient.apiService.getMessages(conversationId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val list = response.body()?.data?.messages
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

    fun sendMessage(text: String, conversationId: String = "1") {
        if (text.isBlank()) return
        scope.launch {
            try {
                val response = ApiClient.apiService.sendMessage(
                    SendMessageRequest(
                        conversationId = conversationId.toIntOrNull() ?: 1,
                        text = text.trim()
                    )
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    fetchMessages(conversationId)
                    fetchConversations()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Send message failed", e)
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
                // Attach saved bearer token to request body as backup transport
                val currentToken = TokenManager.getToken()?.trim()
                val finalRequest = if (request.token.isNullOrBlank() && !currentToken.isNullOrBlank()) {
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