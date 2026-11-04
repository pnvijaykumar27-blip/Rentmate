package com.smamove.rentmate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.dto.*
import com.smamove.rentmate.model.*
import com.smamove.rentmate.repository.*
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    val currentUser: StateFlow<User> = AuthRepository.currentUser
    val isLoading: StateFlow<Boolean> = AuthRepository.isLoading
    val errorMessage: StateFlow<String?> = AuthRepository.errorMessage
    val successMessage: StateFlow<String?> = AuthRepository.successMessage

    fun selectRole(role: UserRole) {
        AuthRepository.setRole(role)
    }

    fun clearMessages() {
        AuthRepository.clearMessages()
    }

    suspend fun login(email: String, password: String): Result<User> {
        return AuthRepository.loginAsync(email, password)
    }

    suspend fun signUp(name: String, email: String, phone: String, role: UserRole, password: String): Result<User> {
        return AuthRepository.signUpAsync(name, email, phone, role, password)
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

    fun refresh(city: String? = null) {
        PropertyRepository.fetchProperties(city)
    }
}

class TenantViewModel : ViewModel() {
    val tenantsList: List<Tenant> get() = TenantRepository.tenants
    val tenants: StateFlow<List<Tenant>> = TenantRepository.tenantsFlow

    fun refresh() {
        TenantRepository.fetchTenants()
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

    suspend fun submitNewRequest(title: String, category: String, description: String, priority: String): Result<MaintenanceRequest> {
        return MaintenanceRepository.submitRequest(title, category, description, priority)
    }

    suspend fun advanceStatus(code: String, nextStatus: String, note: String): Result<Boolean> {
        return MaintenanceRepository.advanceStatus(code, nextStatus, note)
    }
}

class ChatViewModel : ViewModel() {
    val messages: StateFlow<List<ChatMessage>> = ChatRepository.messages
    val conversations: List<Conversation> get() = ChatRepository.conversations
    val conversationsFlow: StateFlow<List<Conversation>> = ChatRepository.conversationsFlow

    fun refreshMessages(conversationId: String? = null) {
        ChatRepository.fetchMessages(conversationId)
    }

    fun refreshConversations() {
        ChatRepository.fetchConversations()
    }

    fun sendMessage(text: String, conversationId: String = "1") {
        ChatRepository.sendMessage(text, conversationId)
    }
}

class ProfileViewModel : ViewModel() {
    val currentUser: StateFlow<User> = AuthRepository.currentUser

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
