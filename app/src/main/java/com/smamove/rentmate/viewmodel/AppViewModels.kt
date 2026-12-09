package com.smamove.rentmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smamove.rentmate.data.local.SettingsDataStore
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.dto.*
import com.smamove.rentmate.model.*
import com.smamove.rentmate.repository.*
import okhttp3.MultipartBody
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    val currentUser: StateFlow<User> = AuthRepository.currentUser
    val profileImageState: StateFlow<String> = AuthRepository.profileImageState
    val isLoading: StateFlow<Boolean> = AuthRepository.isLoading
    val errorMessage: StateFlow<String?> = AuthRepository.errorMessage
    val successMessage: StateFlow<String?> = AuthRepository.successMessage

    fun selectRole(role: UserRole) {
        AuthRepository.setRole(role)
    }

    fun clearMessages() {
        AuthRepository.clearMessages()
    }

    suspend fun login(email: String, password: String, role: String? = null): Result<User> {
        return AuthRepository.loginAsync(email, password, role)
    }

    suspend fun restoreBiometricSession(): Result<User> {
        return AuthRepository.validateAndRestoreBiometricSession()
    }

    suspend fun signUp(name: String, email: String, phone: String, role: UserRole, password: String): Result<User> {
        return AuthRepository.signUpAsync(name, email, phone, role, password)
    }

    suspend fun updateProfilePhotoFromUri(context: android.content.Context, uri: android.net.Uri?): Result<String> {
        return AuthRepository.setLocalProfilePhoto(context, uri, currentUser.value.id)
    }

    suspend fun removeProfilePhoto(context: android.content.Context): Result<Boolean> {
        return AuthRepository.removeProfilePhoto(context, currentUser.value.id)
    }

    suspend fun uploadProfilePhoto(part: okhttp3.MultipartBody.Part): Result<String> {
        return AuthRepository.uploadProfilePhoto(part)
    }

    suspend fun removeProfilePhoto(): Result<Boolean> {
        return AuthRepository.removeProfilePhoto()
    }

    suspend fun updateLocation(
        latitude: Double?,
        longitude: Double?,
        city: String,
        area: String,
        address: String
    ): Result<User> {
        return AuthRepository.updateLocation(latitude, longitude, city, area, address)
    }

    suspend fun updateProfile(
        name: String,
        phone: String,
        city: String,
        area: String,
        address: String
    ): Result<User> {
        return AuthRepository.updateProfile(name, phone, city, area, address)
    }

    suspend fun changePassword(current: String, new: String, confirm: String): Result<String> {
        return AuthRepository.changePassword(current, new, confirm)
    }

    fun refreshProfile() {
        viewModelScope.launch {
            AuthRepository.refreshProfile()
        }
    }

    fun logout() {
        AuthRepository.logout()
    }
}

class DashboardViewModel : ViewModel() {
    val currentUser: StateFlow<User> = AuthRepository.currentUser
    val propertiesList: List<Property> get() = PropertyRepository.properties
    val tenantsList: List<Tenant> get() = TenantRepository.tenants

    val properties: StateFlow<List<Property>> = PropertyRepository.propertiesFlow
    val tenants: StateFlow<List<Tenant>> = TenantRepository.tenantsFlow
    val landlordStats: StateFlow<LandlordStatsDto> = PropertyRepository.landlordStatsFlow
    val payments: StateFlow<List<RentalPayment>> = PaymentRepository.payments
    val requests: StateFlow<List<MaintenanceRequest>> = MaintenanceRepository.requests

    fun refreshData() {
        PropertyRepository.fetchProperties()
        TenantRepository.fetchTenants()
        PaymentRepository.fetchPayments()
        MaintenanceRepository.fetchRequests()
    }
}

class PropertyViewModel : ViewModel() {
    val propertiesList: List<Property> get() = PropertyRepository.properties
    val properties: StateFlow<List<Property>> = PropertyRepository.propertiesFlow
    val isLoading: StateFlow<Boolean> = PropertyRepository.isLoadingFlow
    val isPaginating: StateFlow<Boolean> = PropertyRepository.isPaginatingFlow
    val hasMore: StateFlow<Boolean> = PropertyRepository.hasMoreFlow

    init {
        refresh(force = false)
    }

    fun refresh(
        city: String? = null,
        location: String? = null,
        search: String? = null,
        propertyType: String? = null,
        bhk: Int? = null,
        minRent: Double? = null,
        maxRent: Double? = null,
        sort: String? = null,
        force: Boolean = false
    ) {
        PropertyRepository.fetchProperties(
            city = city,
            location = location,
            search = search,
            propertyType = propertyType,
            minRent = minRent,
            maxRent = maxRent,
            bhk = bhk,
            sort = sort,
            page = 1,
            force = force
        )
    }

    fun loadNextPage() {
        PropertyRepository.loadNextPage()
    }

    fun toggleFavorite(propertyId: String) {
        PropertyRepository.toggleFavorite(propertyId)
    }

    suspend fun deleteProperty(propertyId: String): Result<Boolean> {
        return PropertyRepository.deleteProperty(propertyId)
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
        photoPart: okhttp3.MultipartBody.Part? = null
    ): Result<Boolean> {
        return PropertyRepository.updateProperty(
            id, title, address, city, rentAmount, depositAmount,
            bhk, bathrooms, areaSqFt, furnishing, parking,
            description, status, landlordName, landlordPhone, photoPart
        )
    }

    suspend fun addProperty(
        name: String,
        address: String,
        city: String,
        rent: Double,
        photoPart: MultipartBody.Part? = null
    ): Result<Property> {
        return PropertyRepository.createProperty(name, address, city, rent, photoPart)
    }
}

class TenantViewModel : ViewModel() {
    val tenantsList: List<Tenant> get() = TenantRepository.tenants
    val tenants: StateFlow<List<Tenant>> = TenantRepository.tenantsFlow
    val summary: StateFlow<TenantSummary> = TenantRepository.summaryFlow
    val isLoading: StateFlow<Boolean> = TenantRepository.isLoadingFlow
    val error: StateFlow<String?> = TenantRepository.errorFlow

    private val _selectedTenantDetail = MutableStateFlow<TenantDetail?>(null)
    val selectedTenantDetail: StateFlow<TenantDetail?> = _selectedTenantDetail.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _generatedInvitation = MutableStateFlow<InvitationInfo?>(null)
    val generatedInvitation: StateFlow<InvitationInfo?> = _generatedInvitation.asStateFlow()

    fun refresh(search: String? = null, status: String? = null, force: Boolean = false) {
        TenantRepository.fetchTenants(search = search, status = status, force = force)
    }

    fun addTenant(
        name: String,
        phone: String,
        email: String,
        propertyId: Int,
        monthlyRent: Double,
        securityDeposit: Double,
        moveInDate: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = TenantRepository.addTenant(name, phone, email, propertyId, monthlyRent, securityDeposit, moveInDate)
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Tenant added and assigned successfully!"
                onSuccess()
            }.onFailure { e ->
                onError(e.message ?: "Failed to add tenant")
            }
        }
    }

    fun updateTenant(
        leaseId: Int,
        tenantId: Int,
        name: String,
        phone: String,
        email: String,
        monthlyRent: Double,
        securityDeposit: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = TenantRepository.updateTenant(leaseId, tenantId, name, phone, email, monthlyRent, securityDeposit)
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Tenant details updated!"
                loadTenantDetails(tenantId.toString(), leaseId.toString())
                onSuccess()
            }.onFailure { e ->
                onError(e.message ?: "Failed to update tenant")
            }
        }
    }

    fun deleteTenant(
        leaseId: Int,
        tenantId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = TenantRepository.deleteTenant(leaseId, tenantId)
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Tenant assignment removed."
                onSuccess()
            }.onFailure { e ->
                onError(e.message ?: "Failed to remove tenant")
            }
        }
    }

    fun loadTenantDetails(tenantId: String?, leaseId: String?) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            val res = TenantRepository.getTenantDetails(tenantId, leaseId)
            _isDetailLoading.value = false
            res.onSuccess { detail ->
                _selectedTenantDetail.value = detail
            }.onFailure { e ->
                _actionMessage.value = e.message ?: "Failed to load tenant details"
            }
        }
    }

    fun generateInvitation(
        propertyId: Int,
        monthlyRent: Double? = null,
        depositAmount: Double? = null,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = TenantRepository.generateInvitation(propertyId, monthlyRent, depositAmount)
            _isSubmitting.value = false
            res.onSuccess { info ->
                _generatedInvitation.value = info
            }.onFailure { e ->
                onError(e.message ?: "Failed to generate invitation code")
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearInvitation() {
        _generatedInvitation.value = null
    }
}

class PaymentViewModel : ViewModel() {
    val payments: StateFlow<List<RentalPayment>> = PaymentRepository.payments
    val currentReceipt: StateFlow<RentReceipt?> = PaymentRepository.currentReceipt

    fun refresh(status: String? = null) {
        PaymentRepository.fetchPayments(status)
    }

    suspend fun processPayment(paymentId: String, method: String): Result<RentReceipt> {
        return PaymentRepository.verifyAndPay(paymentId, method)
    }

    fun fetchReceipt(paymentId: String? = null) {
        PaymentRepository.fetchReceipt(paymentId)
    }
}

class MaintenanceViewModel : ViewModel() {
    val requests: StateFlow<List<MaintenanceRequest>> = MaintenanceRepository.requests
    val selectedRequest: StateFlow<MaintenanceRequest?> = MaintenanceRepository.selectedRequest

    fun selectRequest(request: MaintenanceRequest) {
        MaintenanceRepository.selectRequest(request)
    }

    fun refresh() {
        MaintenanceRepository.fetchRequests()
    }

    suspend fun submitNewRequest(
        title: String,
        category: String,
        description: String,
        priority: String,
        photoPart: MultipartBody.Part? = null
    ): Result<MaintenanceRequest> {
        return MaintenanceRepository.submitRequest(title, category, description, priority, photoPart)
    }

    suspend fun advanceStatus(code: String, nextStatus: String, note: String): Result<Boolean> {
        return MaintenanceRepository.advanceStatus(code, nextStatus, note)
    }
}

class ChatViewModel : ViewModel() {
    val messages: StateFlow<List<ChatMessage>> = ChatRepository.messages
    val conversations: List<Conversation> get() = ChatRepository.conversations
    val conversationsFlow: StateFlow<List<Conversation>> = ChatRepository.conversationsFlow
    val activeChatTitle: StateFlow<String?> = ChatRepository.activeChatTitle
    val sendError: StateFlow<String?> = ChatRepository.sendError

    fun setActiveConversation(conversationId: String?, title: String? = null) {
        ChatRepository.setActiveConversation(conversationId, title)
    }

    fun refreshMessages(conversationId: String? = null) {
        ChatRepository.fetchMessages(conversationId)
    }

    fun refreshConversations() {
        ChatRepository.fetchConversations()
    }

    fun sendMessage(
        text: String,
        conversationId: String? = null,
        propertyId: Int? = null,
        onResult: ((Boolean, String?) -> Unit)? = null
    ) {
        ChatRepository.sendMessage(text, conversationId, propertyId, onResult)
    }

    fun clearSendError() {
        ChatRepository.clearSendError()
    }
}

class ProfileViewModel : ViewModel() {
    val currentUser: StateFlow<User> = AuthRepository.currentUser
    val profileImageState: StateFlow<String> = AuthRepository.profileImageState
    val isLoading: StateFlow<Boolean> = AuthRepository.isLoading
    val errorMessage: StateFlow<String?> = AuthRepository.errorMessage
    val successMessage: StateFlow<String?> = AuthRepository.successMessage

    suspend fun updateProfilePhotoFromUri(context: android.content.Context, uri: android.net.Uri?): Result<String> {
        return AuthRepository.setLocalProfilePhoto(context, uri, currentUser.value.id)
    }

    suspend fun removeProfilePhoto(context: android.content.Context): Result<Boolean> {
        return AuthRepository.removeProfilePhoto(context, currentUser.value.id)
    }

    fun refreshProfile() {
        viewModelScope.launch {
            AuthRepository.refreshProfile()
        }
    }

    fun logout() {
        AuthRepository.logout()
    }
}

class RentalPredictionViewModel : ViewModel() {
    val predictionResult: StateFlow<RentalPredictionData?> = RentalPredictionRepository.predictionResult
    val predictionHistory: StateFlow<List<PredictionHistoryItemDto>> = RentalPredictionRepository.predictionHistory
    val recommendations: StateFlow<List<Property>> = RentalPredictionRepository.recommendations
    val isLoading: StateFlow<Boolean> = RentalPredictionRepository.isLoading
    val errorMessage: StateFlow<String?> = RentalPredictionRepository.errorMessage

    fun clearState() {
        RentalPredictionRepository.clearState()
    }

    suspend fun predictRent(
        city: String,
        locality: String,
        propertyType: String,
        bedrooms: Int,
        bathrooms: Int,
        areaSqFt: Double,
        furnishing: String,
        parking: String,
        amenities: List<String>,
        propertyAge: Int = 3,
        propertyId: Int? = null
    ): Result<RentalPredictionData> {
        val token = TokenManager.getToken()?.trim()
        val request = RentPredictionRequest(
            city = city,
            locality = locality,
            propertyType = propertyType,
            bhk = bedrooms,
            bathrooms = bathrooms,
            areaSqft = areaSqFt,
            furnishing = furnishing,
            parking = parking,
            amenities = amenities,
            propertyAge = propertyAge,
            propertyId = propertyId,
            token = token
        )
        return RentalPredictionRepository.predictRent(request)
    }

    suspend fun predictRent(request: RentPredictionRequest): Result<RentalPredictionData> {
        return RentalPredictionRepository.predictRent(request)
    }

    fun loadHistory() {
        RentalPredictionRepository.fetchPredictionHistory()
    }

    fun loadRecommendations(
        propertyId: String? = null,
        city: String? = null,
        propertyType: String? = null,
        maxRent: Double? = null,
        bedrooms: Int? = null
    ) {
        RentalPredictionRepository.fetchRecommendations(propertyId, city, propertyType, maxRent, bedrooms)
    }
}

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsDataStore = SettingsDataStore.getInstance(application)

    val isDarkMode: StateFlow<Boolean> = settingsDataStore.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(enabled)
        }
    }
}
